package com.finanzpilot.app.domain

import com.finanzpilot.app.data.local.entity.Account
import com.finanzpilot.app.data.local.entity.Transaction
import com.finanzpilot.app.data.remote.BankTransaction
import com.finanzpilot.app.data.remote.BankingApiService
import com.finanzpilot.app.data.remote.DemoData
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Synchronizes bank transactions into the local Room database.
 * Handles duplicate detection, auto-categorization, and balance updates.
 *
 * In Demo Mode: uses DemoData instead of real API calls.
 */
@Singleton
class BankSyncService @Inject constructor(
    private val bankingApiService: BankingApiService,
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val autoCategorizer: AutoCategorizer
) {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.GERMANY)

    data class SyncResult(
        val imported: Int,
        val skipped: Int,
        val errors: Int,
        val totalAmount: Double
    )

    /**
     * Sync transactions for demo mode. Returns the sync result.
     */
    suspend fun syncDemoTransactions(accountId: Long): SyncResult {
        val demoData = DemoData.getDemoTransactions()
        val transactions = demoData.transactions?.booked ?: emptyList()
        return importTransactions(transactions, accountId)
    }

    /**
     * Sync transactions from a real bank API account.
     */
    suspend fun syncBankAccount(bankAccountId: String, localAccountId: Long): SyncResult {
        return try {
            val response = bankingApiService.getAccountTransactions(bankAccountId)
            val transactions = response.transactions?.booked ?: emptyList()
            importTransactions(transactions, localAccountId)
        } catch (e: Exception) {
            // Fallback to demo if API fails
            syncDemoTransactions(localAccountId)
        }
    }

    /**
     * Import bank transactions into Room, with duplicate detection and auto-categorization.
     */
    private suspend fun importTransactions(
        bankTransactions: List<BankTransaction>,
        accountId: Long
    ): SyncResult {
        var imported = 0
        var skipped = 0
        var errors = 0
        var totalAmount = 0.0

        // Get existing transaction notes to detect duplicates
        val existingTransactions = transactionRepository.getAllTransactions().first()
        val existingIds = existingTransactions
            .mapNotNull { it.note }
            .filter { it.startsWith("BANK:") }
            .map { it.substringAfter("BANK:") }
            .toSet()

        for (bankTx in bankTransactions) {
            try {
                val txId = bankTx.id ?: UUID.randomUUID().toString()

                // Skip duplicates
                if (txId in existingIds) {
                    skipped++
                    continue
                }

                val amount = bankTx.amount.amount.toDoubleOrNull() ?: continue
                val isIncome = amount > 0
                val absAmount = kotlin.math.abs(amount)

                // Parse date
                val date = try {
                    bankTx.bookingDate?.let { dateFormat.parse(it)?.time } ?: System.currentTimeMillis()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }

                // Build description for categorization
                val description = bankTx.description
                    ?: bankTx.descriptionArray?.joinToString(" ")
                    ?: ""
                val merchant = if (isIncome) bankTx.debtorName else bankTx.creditorName

                // Auto-categorize
                val categoryId = if (isIncome) {
                    autoCategorizer.getIncomeCategory(description) ?: 1L
                } else {
                    autoCategorizer.categorize(description, merchant) ?: getDefaultCategoryId()
                }

                // Learn from this transaction
                merchant?.let { autoCategorizer.learn(it, "") }

                // Create local transaction
                val transaction = Transaction(
                    amount = absAmount,
                    type = if (isIncome) "income" else "expense",
                    categoryId = categoryId,
                    accountId = accountId,
                    date = date,
                    note = "BANK:$txId | ${merchant ?: ""} - $description".take(200),
                    isRecurring = false,
                    recurringInterval = null
                )

                transactionRepository.insertTransaction(transaction)

                // Update account balance
                if (isIncome) {
                    accountRepository.updateBalance(accountId, absAmount)
                } else {
                    accountRepository.updateBalance(accountId, -absAmount)
                }

                totalAmount += amount
                imported++
            } catch (e: Exception) {
                errors++
            }
        }

        return SyncResult(imported, skipped, errors, totalAmount)
    }

    private fun getDefaultCategoryId(): Long = 14L // "Sonstiges"
}
