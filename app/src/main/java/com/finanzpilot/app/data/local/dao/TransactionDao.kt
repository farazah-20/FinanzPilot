package com.finanzpilot.app.data.local.dao

import androidx.room.*
import com.finanzpilot.app.data.local.entity.CategorySpending
import com.finanzpilot.app.data.local.entity.MonthlyTotal
import com.finanzpilot.app.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): Transaction?

    @Query("""
        SELECT * FROM transactions 
        WHERE date BETWEEN :startDate AND :endDate 
        ORDER BY date DESC
    """)
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>

    @Query("""
        SELECT * FROM transactions 
        WHERE categoryId = :categoryId 
        ORDER BY date DESC
    """)
    fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>>

    @Query("""
        SELECT * FROM transactions 
        WHERE type = :type 
        ORDER BY date DESC
    """)
    fun getTransactionsByType(type: String): Flow<List<Transaction>>

    @Query("""
        SELECT * FROM transactions 
        WHERE note LIKE '%' || :query || '%' 
        ORDER BY date DESC
    """)
    fun searchTransactions(query: String): Flow<List<Transaction>>

    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = 'income' AND date BETWEEN :startDate AND :endDate
    """)
    fun getTotalIncome(startDate: Long, endDate: Long): Flow<Double?>

    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = 'expense' AND date BETWEEN :startDate AND :endDate
    """)
    fun getTotalExpense(startDate: Long, endDate: Long): Flow<Double?>

    @Query("""
        SELECT c.id as categoryId, c.name as categoryName, c.color as categoryColor, 
               c.icon as categoryIcon, SUM(t.amount) as totalAmount
        FROM transactions t 
        INNER JOIN categories c ON t.categoryId = c.id 
        WHERE t.type = 'expense' AND t.date BETWEEN :startDate AND :endDate
        GROUP BY t.categoryId
        ORDER BY totalAmount DESC
    """)
    fun getSpendingByCategory(startDate: Long, endDate: Long): Flow<List<CategorySpending>>

    @Query("""
        SELECT 
            CAST(strftime('%m', datetime(date/1000, 'unixepoch')) AS INTEGER) as month,
            CAST(strftime('%Y', datetime(date/1000, 'unixepoch')) AS INTEGER) as year,
            SUM(CASE WHEN type = 'income' THEN amount ELSE 0 END) as totalIncome,
            SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END) as totalExpense
        FROM transactions
        WHERE date BETWEEN :startDate AND :endDate
        GROUP BY year, month
        ORDER BY year ASC, month ASC
    """)
    fun getMonthlyTotals(startDate: Long, endDate: Long): Flow<List<MonthlyTotal>>

    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = 'expense' AND categoryId = :categoryId 
        AND date BETWEEN :startDate AND :endDate
    """)
    fun getCategorySpending(categoryId: Long, startDate: Long, endDate: Long): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
}
