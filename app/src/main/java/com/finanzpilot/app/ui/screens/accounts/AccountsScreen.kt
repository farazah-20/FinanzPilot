package com.finanzpilot.app.ui.screens.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanzpilot.app.ui.components.StatCard
import com.finanzpilot.app.ui.components.getCategoryIcon
import com.finanzpilot.app.ui.theme.*
import com.finanzpilot.app.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    onNavigateBack: () -> Unit,
    viewModel: AccountsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konten") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.showAddDialog() }) {
                        Icon(Icons.Filled.Add, contentDescription = "Konto hinzufügen")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StatCard(
                    title = "Gesamtsaldo",
                    value = CurrencyFormatter.format(uiState.totalBalance),
                    icon = Icons.Filled.AccountBalanceWallet,
                    iconTint = Secondary,
                    gradient = GradientPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(uiState.accounts) { account ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape)
                                .background(Color(account.color).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                getCategoryIcon(account.icon), null,
                                tint = Color(account.color), modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(account.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                when (account.type) {
                                    "cash" -> "Bargeld"
                                    "bank" -> "Bankkonto"
                                    "credit_card" -> "Kreditkarte"
                                    "savings" -> "Sparkonto"
                                    else -> account.type
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                CurrencyFormatter.format(account.balance),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (account.balance >= 0) IncomeGreen else ExpenseRed
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { viewModel.showAddDialog(account) }) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Add/Edit dialog
        if (uiState.showAddDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.hideDialog() },
                title = { Text(if (uiState.editingAccount != null) "Konto bearbeiten" else "Neues Konto") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = uiState.accountName,
                            onValueChange = { viewModel.updateName(it) },
                            label = { Text("Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Typ", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("bank" to "Bank", "cash" to "Bargeld", "credit_card" to "Kredit", "savings" to "Spar").forEach { (key, label) ->
                                FilterChip(
                                    selected = uiState.accountType == key,
                                    onClick = { viewModel.updateType(key) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = uiState.accountBalance,
                            onValueChange = { viewModel.updateBalance(it) },
                            label = { Text("Anfangssaldo") },
                            prefix = { Text("€ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.saveAccount() },
                        enabled = uiState.accountName.isNotBlank()
                    ) { Text("Speichern") }
                },
                dismissButton = {
                    if (uiState.editingAccount != null) {
                        TextButton(
                            onClick = {
                                uiState.editingAccount?.let { viewModel.deleteAccount(it) }
                                viewModel.hideDialog()
                            }
                        ) { Text("Löschen", color = MaterialTheme.colorScheme.error) }
                    }
                    TextButton(onClick = { viewModel.hideDialog() }) { Text("Abbrechen") }
                }
            )
        }
    }
}
