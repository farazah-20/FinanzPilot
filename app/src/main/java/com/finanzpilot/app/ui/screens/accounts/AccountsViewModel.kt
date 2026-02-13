package com.finanzpilot.app.ui.screens.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finanzpilot.app.data.local.entity.Account
import com.finanzpilot.app.data.repository.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountsUiState(
    val accounts: List<Account> = emptyList(),
    val totalBalance: Double = 0.0,
    val showAddDialog: Boolean = false,
    val editingAccount: Account? = null,
    val accountName: String = "",
    val accountType: String = "bank",
    val accountBalance: String = "0"
)

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _showAddDialog = MutableStateFlow(false)
    private val _editingAccount = MutableStateFlow<Account?>(null)
    private val _accountName = MutableStateFlow("")
    private val _accountType = MutableStateFlow("bank")
    private val _accountBalance = MutableStateFlow("0")

    val uiState: StateFlow<AccountsUiState> = combine(
        accountRepository.getAllAccounts(),
        accountRepository.getTotalBalance(),
        _showAddDialog,
        _editingAccount,
        _accountName
    ) { accounts, balance, showDialog, editing, name ->
        AccountsUiState(
            accounts = accounts,
            totalBalance = balance ?: 0.0,
            showAddDialog = showDialog,
            editingAccount = editing,
            accountName = name,
            accountType = _accountType.value,
            accountBalance = _accountBalance.value
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccountsUiState())

    fun showAddDialog(account: Account? = null) {
        _editingAccount.value = account
        _accountName.value = account?.name ?: ""
        _accountType.value = account?.type ?: "bank"
        _accountBalance.value = account?.balance?.toString() ?: "0"
        _showAddDialog.value = true
    }

    fun hideDialog() {
        _showAddDialog.value = false
        _editingAccount.value = null
    }

    fun updateName(name: String) { _accountName.value = name }
    fun updateType(type: String) { _accountType.value = type }
    fun updateBalance(balance: String) {
        if (balance.isEmpty() || balance.matches(Regex("^-?\\d*\\.?\\d{0,2}$"))) {
            _accountBalance.value = balance
        }
    }

    fun saveAccount() {
        val name = _accountName.value.ifBlank { return }
        val balance = _accountBalance.value.toDoubleOrNull() ?: 0.0
        val type = _accountType.value
        val icon = when (type) {
            "cash" -> "AccountBalanceWallet"
            "credit_card" -> "CreditCard"
            "savings" -> "Savings"
            else -> "AccountBalance"
        }
        val color = when (type) {
            "cash" -> 0xFF4CAF50
            "credit_card" -> 0xFFE91E63
            "savings" -> 0xFFFF9800
            else -> 0xFF1565C0
        }

        viewModelScope.launch {
            val editing = _editingAccount.value
            if (editing != null) {
                accountRepository.updateAccount(editing.copy(name = name, type = type, balance = balance, icon = icon, color = color))
            } else {
                accountRepository.insertAccount(Account(name = name, type = type, balance = balance, icon = icon, color = color))
            }
            hideDialog()
        }
    }

    fun deleteAccount(account: Account) {
        viewModelScope.launch {
            accountRepository.deleteAccount(account)
        }
    }
}
