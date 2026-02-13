package com.finanzpilot.app.data.local.entity

/**
 * Helper data class for category spending aggregation queries.
 */
data class CategorySpending(
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Long,
    val categoryIcon: String,
    val totalAmount: Double
)

/**
 * Helper data class for monthly spending aggregation queries.
 */
data class MonthlyTotal(
    val month: Int,
    val year: Int,
    val totalIncome: Double,
    val totalExpense: Double
)
