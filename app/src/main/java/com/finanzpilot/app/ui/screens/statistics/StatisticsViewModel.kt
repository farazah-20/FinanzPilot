package com.finanzpilot.app.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finanzpilot.app.data.local.entity.CategorySpending
import com.finanzpilot.app.data.local.entity.MonthlyTotal
import com.finanzpilot.app.data.repository.TransactionRepository
import com.finanzpilot.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class StatisticsUiState(
    val categorySpending: List<CategorySpending> = emptyList(),
    val monthlyTotals: List<MonthlyTotal> = emptyList(),
    val totalExpense: Double = 0.0,
    val totalIncome: Double = 0.0
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val currentYear = DateUtils.getCurrentYear()
    private val yearStart = DateUtils.getStartOfYear(currentYear)
    private val yearEnd = DateUtils.getEndOfYear(currentYear)
    private val monthStart = DateUtils.getStartOfMonth(currentYear, DateUtils.getCurrentMonth())
    private val monthEnd = DateUtils.getEndOfMonth(currentYear, DateUtils.getCurrentMonth())

    val uiState: StateFlow<StatisticsUiState> = combine(
        transactionRepository.getSpendingByCategory(monthStart, monthEnd),
        transactionRepository.getMonthlyTotals(yearStart, yearEnd),
        transactionRepository.getTotalIncome(monthStart, monthEnd),
        transactionRepository.getTotalExpense(monthStart, monthEnd)
    ) { spending, monthly, income, expense ->
        StatisticsUiState(
            categorySpending = spending,
            monthlyTotals = monthly,
            totalIncome = income ?: 0.0,
            totalExpense = expense ?: 0.0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatisticsUiState())
}
