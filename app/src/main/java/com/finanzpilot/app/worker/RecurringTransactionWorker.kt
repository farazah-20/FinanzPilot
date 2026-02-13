package com.finanzpilot.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finanzpilot.app.data.local.entity.Transaction
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import com.finanzpilot.app.util.CurrencyFormatter
import com.finanzpilot.app.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Background worker that checks for recurring transactions and auto-creates them
 * when they are due. Runs once per day.
 *
 * Logic:
 * 1. Find all transactions marked as recurring
 * 2. Check if enough time has passed since the last occurrence
 * 3. If due, create a new transaction with today's date
 * 4. Notify the user about auto-created transactions
 */
@HiltWorker
class RecurringTransactionWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val allTransactions = transactionRepository.getAllTransactions().first()
            val recurringTransactions = allTransactions.filter { it.isRecurring && it.recurringInterval != null }

            val today = Calendar.getInstance()
            var createdCount = 0
            var totalAmount = 0.0

            for (recurring in recurringTransactions) {
                if (shouldCreateNow(recurring, today)) {
                    // Create new transaction
                    val newTransaction = recurring.copy(
                        id = 0,
                        date = today.timeInMillis,
                        isRecurring = false, // The new one is not recurring itself
                        note = "AUTO: ${recurring.note.ifBlank { "Wiederkehrend" }}"
                    )
                    transactionRepository.insertTransaction(newTransaction)

                    // Update account balance
                    if (recurring.type == "income") {
                        accountRepository.updateBalance(recurring.accountId, recurring.amount)
                    } else {
                        accountRepository.updateBalance(recurring.accountId, -recurring.amount)
                    }

                    totalAmount += recurring.amount
                    createdCount++
                }
            }

            if (createdCount > 0) {
                notificationHelper.showRecurringBooked(
                    createdCount,
                    CurrencyFormatter.format(totalAmount)
                )
            }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private fun shouldCreateNow(transaction: Transaction, today: Calendar): Boolean {
        val lastDate = Calendar.getInstance().apply { timeInMillis = transaction.date }
        val daysSince = ((today.timeInMillis - lastDate.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()

        return when (transaction.recurringInterval) {
            "daily" -> daysSince >= 1
            "weekly" -> daysSince >= 7
            "monthly" -> {
                val monthsSince = (today.get(Calendar.YEAR) - lastDate.get(Calendar.YEAR)) * 12 +
                    (today.get(Calendar.MONTH) - lastDate.get(Calendar.MONTH))
                monthsSince >= 1
            }
            "yearly" -> {
                val yearsSince = today.get(Calendar.YEAR) - lastDate.get(Calendar.YEAR)
                yearsSince >= 1
            }
            else -> false
        }
    }
}
