package com.finanzpilot.app.ui.screens.banking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finanzpilot.app.data.local.entity.Account
import com.finanzpilot.app.data.remote.DemoData
import com.finanzpilot.app.data.remote.InstitutionResponse
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.domain.BankSyncService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BankConnectionUiState(
    val institutions: List<InstitutionResponse> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val searchQuery: String = "",
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val selectedInstitution: InstitutionResponse? = null,
    val showConnectDialog: Boolean = false
)

@HiltViewModel
class BankConnectionViewModel @Inject constructor(
    private val bankSyncService: BankSyncService,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _syncMessage = MutableStateFlow<String?>(null)
    private val _selectedInstitution = MutableStateFlow<InstitutionResponse?>(null)
    private val _showConnectDialog = MutableStateFlow(false)

    val uiState: StateFlow<BankConnectionUiState> = combine(
        _searchQuery,
        accountRepository.getAllAccounts(),
        _isSyncing,
        _syncMessage,
        _showConnectDialog
    ) { query, accounts, syncing, message, showDialog ->
        val filteredInstitutions = DemoData.demoInstitutions.filter {
            query.isBlank() || it.name.contains(query, ignoreCase = true)
        }
        BankConnectionUiState(
            institutions = filteredInstitutions,
            accounts = accounts,
            searchQuery = query,
            isSyncing = syncing,
            syncMessage = message,
            selectedInstitution = _selectedInstitution.value,
            showConnectDialog = showDialog
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BankConnectionUiState())

    fun updateSearch(query: String) { _searchQuery.value = query }

    fun selectInstitution(institution: InstitutionResponse) {
        _selectedInstitution.value = institution
        _showConnectDialog.value = true
    }

    fun dismissDialog() {
        _showConnectDialog.value = false
        _selectedInstitution.value = null
    }

    fun connectBank(institution: InstitutionResponse) {
        viewModelScope.launch {
            _showConnectDialog.value = false
            _isSyncing.value = true
            _syncMessage.value = "Verbinde mit ${institution.name}..."

            // Create account if not exists
            val accounts = accountRepository.getAllAccounts().first()
            val existingAccount = accounts.find { it.name == institution.name }
            val accountId = existingAccount?.id ?: run {
                val newAccount = Account(
                    name = institution.name,
                    type = "bank",
                    balance = 0.0,
                    icon = "AccountBalance",
                    color = 0xFF1565C0
                )
                accountRepository.insertAccount(newAccount)
                accountRepository.getAllAccounts().first().last().id
            }

            _syncMessage.value = "Importiere Transaktionen..."

            // Sync demo data
            val result = bankSyncService.syncDemoTransactions(accountId)

            _syncMessage.value = "✅ ${result.imported} Transaktionen importiert, ${result.skipped} übersprungen"
            _isSyncing.value = false

            // Clear message after 5s
            kotlinx.coroutines.delay(5000)
            _syncMessage.value = null
        }
    }

    fun syncAllAccounts() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = "Synchronisiere alle Konten..."

            val accounts = accountRepository.getAllAccounts().first()
            var totalImported = 0

            for (account in accounts) {
                _syncMessage.value = "Sync: ${account.name}..."
                val result = bankSyncService.syncDemoTransactions(account.id)
                totalImported += result.imported
            }

            _syncMessage.value = "✅ $totalImported neue Transaktionen importiert"
            _isSyncing.value = false

            kotlinx.coroutines.delay(5000)
            _syncMessage.value = null
        }
    }
}
