package com.finanzpilot.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finanzpilot.app.data.repository.BudgetRepository
import com.finanzpilot.app.data.repository.CategoryRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import com.finanzpilot.app.util.CurrencyFormatter
import com.finanzpilot.app.util.DateUtils
import com.finanzpilot.app.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Periodically checks budget usage and sends notifications:
 * - Warning at 80%: "Budget-Warnung"
 * - Alert at 100%: "Budget überschritten"
 * Runs every 6 hours via WorkManager.
 */
@HiltWorker
class BudgetCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val currentMonth = DateUtils.getCurrentMonth()
            val currentYear = DateUtils.getCurrentYear()
            val monthStart = DateUtils.getStartOfMonth(currentYear, currentMonth)
            val monthEnd = DateUtils.getEndOfMonth(currentYear, currentMonth)

            val budgets = budgetRepository.getBudgetsByMonth(currentMonth, currentYear).first()
            val categories = categoryRepository.getAllCategories().first()
            val categoryMap = categories.associateBy { it.id }

            val spending = transactionRepository.getSpendingByCategory(monthStart, monthEnd).first()
            val spendingMap = spending.associate { it.categoryId to it.totalAmount }

            for (budget in budgets) {
                val spent = spendingMap[budget.categoryId] ?: 0.0
                val percent = ((spent / budget.monthlyLimit) * 100).toInt()
                val categoryName = categoryMap[budget.categoryId]?.name ?: "Unbekannt"
                val spentFormatted = CurrencyFormatter.format(spent)
                val limitFormatted = CurrencyFormatter.format(budget.monthlyLimit)

                when {
                    percent >= 100 -> {
                        notificationHelper.showBudgetExceeded(
                            categoryName, spentFormatted, limitFormatted
                        )
                    }
                    percent >= 80 -> {
                        notificationHelper.showBudgetWarning(
                            categoryName, percent, spentFormatted, limitFormatted
                        )
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.success() // Don't retry budget checks, not critical
        }
    }
}
