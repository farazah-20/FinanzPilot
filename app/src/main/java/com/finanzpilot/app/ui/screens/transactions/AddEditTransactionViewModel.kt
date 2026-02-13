package com.finanzpilot.app.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finanzpilot.app.data.local.entity.Account
import com.finanzpilot.app.data.local.entity.Category
import com.finanzpilot.app.data.local.entity.Transaction
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.data.repository.CategoryRepository
import com.finanzpilot.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditTransactionUiState(
    val amount: String = "",
    val type: String = "expense",
    val selectedCategoryId: Long? = null,
    val selectedAccountId: Long? = null,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val isRecurring: Boolean = false,
    val recurringInterval: String? = null,
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val isEditing: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditTransactionUiState())
    val uiState: StateFlow<AddEditTransactionUiState> = _uiState.asStateFlow()

    private var originalTransaction: Transaction? = null

    init {
        viewModelScope.launch {
            combine(
                categoryRepository.getAllCategories(),
                accountRepository.getAllAccounts()
            ) { categories, accounts ->
                _uiState.update {
                    it.copy(
                        categories = categories,
                        accounts = accounts,
                        selectedAccountId = it.selectedAccountId ?: accounts.firstOrNull()?.id
                    )
                }
            }.collect()
        }
    }

    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(id)
            if (transaction != null) {
                originalTransaction = transaction
                _uiState.update {
                    it.copy(
                        amount = transaction.amount.toString(),
                        type = transaction.type,
                        selectedCategoryId = transaction.categoryId,
                        selectedAccountId = transaction.accountId,
                        date = transaction.date,
                        note = transaction.note,
                        isRecurring = transaction.isRecurring,
                        recurringInterval = transaction.recurringInterval,
                        isEditing = true
                    )
                }
            }
        }
    }

    fun updateAmount(amount: String) {
        // Only allow valid numeric input
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.update { it.copy(amount = amount) }
        }
    }

    fun updateType(type: String) {
        _uiState.update { it.copy(type = type) }
    }

    fun updateCategory(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun updateAccount(accountId: Long) {
        _uiState.update { it.copy(selectedAccountId = accountId) }
    }

    fun updateDate(date: Long) {
        _uiState.update { it.copy(date = date) }
    }

    fun updateNote(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun updateRecurring(isRecurring: Boolean) {
        _uiState.update { it.copy(isRecurring = isRecurring, recurringInterval = if (isRecurring) "monthly" else null) }
    }

    fun updateRecurringInterval(interval: String) {
        _uiState.update { it.copy(recurringInterval = interval) }
    }

    fun saveTransaction() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull() ?: return
        val accountId = state.selectedAccountId ?: return

        viewModelScope.launch {
            if (state.isEditing && originalTransaction != null) {
                // Revert old balance
                val oldMultiplier = if (originalTransaction!!.type == "income") -1.0 else 1.0
                accountRepository.updateBalance(originalTransaction!!.accountId, originalTransaction!!.amount * oldMultiplier)

                // Update transaction
                val updated = originalTransaction!!.copy(
                    amount = amount,
                    type = state.type,
                    categoryId = state.selectedCategoryId,
                    accountId = accountId,
                    date = state.date,
                    note = state.note,
                    isRecurring = state.isRecurring,
                    recurringInterval = state.recurringInterval
                )
                transactionRepository.updateTransaction(updated)
            } else {
                val transaction = Transaction(
                    amount = amount,
                    type = state.type,
                    categoryId = state.selectedCategoryId,
                    accountId = accountId,
                    date = state.date,
                    note = state.note,
                    isRecurring = state.isRecurring,
                    recurringInterval = state.recurringInterval
                )
                transactionRepository.insertTransaction(transaction)
            }

            // Apply new balance
            val newMultiplier = if (state.type == "income") 1.0 else -1.0
            accountRepository.updateBalance(accountId, amount * newMultiplier)

            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun deleteTransaction() {
        val original = originalTransaction ?: return
        viewModelScope.launch {
            val multiplier = if (original.type == "income") -1.0 else 1.0
            accountRepository.updateBalance(original.accountId, original.amount * multiplier)
            transactionRepository.deleteTransaction(original)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }
}
