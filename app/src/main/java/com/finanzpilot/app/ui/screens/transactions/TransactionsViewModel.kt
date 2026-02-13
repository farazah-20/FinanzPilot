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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: Map<Long, Category> = emptyMap(),
    val accounts: Map<Long, Account> = emptyMap(),
    val searchQuery: String = "",
    val selectedFilter: String = "all" // "all", "income", "expense"
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("all")

    val uiState: StateFlow<TransactionsUiState> = combine(
        _searchQuery.flatMapLatest { query ->
            if (query.isBlank()) transactionRepository.getAllTransactions()
            else transactionRepository.searchTransactions(query)
        },
        categoryRepository.getAllCategories(),
        accountRepository.getAllAccounts(),
        _searchQuery,
        _selectedFilter
    ) { transactions, categories, accounts, query, filter ->
        val filtered = when (filter) {
            "income" -> transactions.filter { it.type == "income" }
            "expense" -> transactions.filter { it.type == "expense" }
            else -> transactions
        }
        TransactionsUiState(
            transactions = filtered,
            categories = categories.associateBy { it.id },
            accounts = accounts.associateBy { it.id },
            searchQuery = query,
            selectedFilter = filter
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionsUiState())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            // Revert balance
            val multiplier = if (transaction.type == "income") -1.0 else 1.0
            accountRepository.updateBalance(transaction.accountId, transaction.amount * multiplier)
            transactionRepository.deleteTransaction(transaction)
        }
    }
}
