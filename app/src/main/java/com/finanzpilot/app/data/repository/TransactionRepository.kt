package com.finanzpilot.app.data.repository

import com.finanzpilot.app.data.local.dao.TransactionDao
import com.finanzpilot.app.data.local.entity.CategorySpending
import com.finanzpilot.app.data.local.entity.MonthlyTotal
import com.finanzpilot.app.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()

    fun getRecentTransactions(limit: Int = 5): Flow<List<Transaction>> =
        transactionDao.getRecentTransactions(limit)

    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate)

    fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsByCategory(categoryId)

    fun searchTransactions(query: String): Flow<List<Transaction>> =
        transactionDao.searchTransactions(query)

    fun getTotalIncome(startDate: Long, endDate: Long): Flow<Double?> =
        transactionDao.getTotalIncome(startDate, endDate)

    fun getTotalExpense(startDate: Long, endDate: Long): Flow<Double?> =
        transactionDao.getTotalExpense(startDate, endDate)

    fun getSpendingByCategory(startDate: Long, endDate: Long): Flow<List<CategorySpending>> =
        transactionDao.getSpendingByCategory(startDate, endDate)

    fun getMonthlyTotals(startDate: Long, endDate: Long): Flow<List<MonthlyTotal>> =
        transactionDao.getMonthlyTotals(startDate, endDate)

    fun getCategorySpending(categoryId: Long, startDate: Long, endDate: Long): Flow<Double?> =
        transactionDao.getCategorySpending(categoryId, startDate, endDate)

    suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getTransactionById(id)

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.deleteTransaction(transaction)
}
