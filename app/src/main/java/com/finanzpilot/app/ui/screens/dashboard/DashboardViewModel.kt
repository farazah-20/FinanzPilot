package com.finanzpilot.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finanzpilot.app.data.local.entity.Category
import com.finanzpilot.app.data.local.entity.Transaction
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.data.repository.CategoryRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import com.finanzpilot.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class DashboardUiState(
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val categories: Map<Long, Category> = emptyMap()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val currentMonth = DateUtils.getCurrentMonth()
    private val currentYear = DateUtils.getCurrentYear()
    private val monthStart = DateUtils.getStartOfMonth(currentYear, currentMonth)
    private val monthEnd = DateUtils.getEndOfMonth(currentYear, currentMonth)

    val uiState: StateFlow<DashboardUiState> = combine(
        accountRepository.getTotalBalance(),
        transactionRepository.getTotalIncome(monthStart, monthEnd),
        transactionRepository.getTotalExpense(monthStart, monthEnd),
        transactionRepository.getRecentTransactions(5),
        categoryRepository.getAllCategories()
    ) { balance, income, expense, transactions, categories ->
        DashboardUiState(
            totalBalance = balance ?: 0.0,
            monthlyIncome = income ?: 0.0,
            monthlyExpense = expense ?: 0.0,
            recentTransactions = transactions,
            categories = categories.associateBy { it.id }
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DashboardUiState()
    )
}
