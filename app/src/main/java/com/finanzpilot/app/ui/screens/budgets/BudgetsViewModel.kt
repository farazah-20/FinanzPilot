package com.finanzpilot.app.ui.screens.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finanzpilot.app.data.local.entity.Budget
import com.finanzpilot.app.data.local.entity.Category
import com.finanzpilot.app.data.repository.BudgetRepository
import com.finanzpilot.app.data.repository.CategoryRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import com.finanzpilot.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetWithSpending(
    val budget: Budget,
    val category: Category,
    val spent: Double
)

data class BudgetsUiState(
    val budgets: List<BudgetWithSpending> = emptyList(),
    val categories: List<Category> = emptyList(),
    val showAddDialog: Boolean = false,
    val selectedCategoryId: Long? = null,
    val budgetAmount: String = ""
)

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val currentMonth = DateUtils.getCurrentMonth()
    private val currentYear = DateUtils.getCurrentYear()
    private val monthStart = DateUtils.getStartOfMonth(currentYear, currentMonth)
    private val monthEnd = DateUtils.getEndOfMonth(currentYear, currentMonth)

    private val _showAddDialog = MutableStateFlow(false)
    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    private val _budgetAmount = MutableStateFlow("")

    val uiState: StateFlow<BudgetsUiState> = combine(
        budgetRepository.getBudgetsByMonth(currentMonth, currentYear),
        categoryRepository.getAllCategories(),
        _showAddDialog,
        _selectedCategoryId,
        _budgetAmount
    ) { budgets, categories, showDialog, selectedCat, amount ->
        val categoryMap = categories.associateBy { it.id }
        BudgetsUiState(
            budgets = budgets.mapNotNull { budget ->
                categoryMap[budget.categoryId]?.let { category ->
                    BudgetWithSpending(budget, category, 0.0)
                }
            },
            categories = categories,
            showAddDialog = showDialog,
            selectedCategoryId = selectedCat,
            budgetAmount = amount
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BudgetsUiState())

    fun showAddDialog() { _showAddDialog.value = true }
    fun hideAddDialog() { _showAddDialog.value = false }
    fun updateSelectedCategory(id: Long) { _selectedCategoryId.value = id }
    fun updateBudgetAmount(amount: String) {
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _budgetAmount.value = amount
        }
    }

    fun saveBudget() {
        val categoryId = _selectedCategoryId.value ?: return
        val amount = _budgetAmount.value.toDoubleOrNull() ?: return

        viewModelScope.launch {
            val existing = budgetRepository.getBudgetForCategory(categoryId, currentMonth, currentYear)
            if (existing != null) {
                budgetRepository.updateBudget(existing.copy(monthlyLimit = amount))
            } else {
                budgetRepository.insertBudget(
                    Budget(
                        categoryId = categoryId,
                        monthlyLimit = amount,
                        month = currentMonth,
                        year = currentYear
                    )
                )
            }
            _showAddDialog.value = false
            _selectedCategoryId.value = null
            _budgetAmount.value = ""
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(budget)
        }
    }
}
