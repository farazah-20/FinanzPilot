package com.finanzpilot.app.ui.screens.transactions

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanzpilot.app.ui.components.TransactionItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel = hiltViewModel(),
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header
        item {
            Text(
                text = "Transaktionen",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Suchen...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Suchen") },
                trailingIcon = {
                    if (uiState.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Löschen")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Filter Chips
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.animateContentSize()
            ) {
                FilterChip(
                    selected = uiState.selectedFilter == "all",
                    onClick = { viewModel.updateFilter("all") },
                    label = { Text("Alle") },
                    leadingIcon = if (uiState.selectedFilter == "all") {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = uiState.selectedFilter == "income",
                    onClick = { viewModel.updateFilter("income") },
                    label = { Text("Einnahmen") },
                    leadingIcon = if (uiState.selectedFilter == "income") {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = uiState.selectedFilter == "expense",
                    onClick = { viewModel.updateFilter("expense") },
                    label = { Text("Ausgaben") },
                    leadingIcon = if (uiState.selectedFilter == "expense") {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Transaction count
        item {
            Text(
                text = "${uiState.transactions.size} Transaktionen",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Transactions List
        if (uiState.transactions.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) "Keine Ergebnisse" else "Keine Transaktionen",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.transactions, key = { it.id }) { transaction ->
                val category = uiState.categories[transaction.categoryId]
                val account = uiState.accounts[transaction.accountId]

                var showDeleteDialog by remember { mutableStateOf(false) }

                TransactionItem(
                    amount = transaction.amount,
                    type = transaction.type,
                    categoryName = category?.name ?: "Sonstiges",
                    categoryIcon = category?.icon ?: "MoreHoriz",
                    categoryColor = category?.color ?: 0xFF607D8B,
                    accountName = account?.name ?: "",
                    date = transaction.date,
                    note = transaction.note,
                    onClick = { onNavigateToEdit(transaction.id) }
                )

                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Transaktion löschen?") },
                        text = { Text("Diese Aktion kann nicht rückgängig gemacht werden.") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.deleteTransaction(transaction)
                                    showDeleteDialog = false
                                }
                            ) {
                                Text("Löschen", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("Abbrechen")
                            }
                        }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
