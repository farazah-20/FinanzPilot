package com.finanzpilot.app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanzpilot.app.ui.components.StatCard
import com.finanzpilot.app.ui.components.TransactionItem
import com.finanzpilot.app.ui.theme.*
import com.finanzpilot.app.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigateToTransactions: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToAccounts: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "FinanzPilot",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Deine Finanzen im Blick",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Total Balance Card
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

        // Income / Expense Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Einnahmen",
                    value = CurrencyFormatter.format(uiState.monthlyIncome),
                    icon = Icons.Filled.TrendingUp,
                    iconTint = IncomeGreen,
                    subtitle = "Dieser Monat",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Ausgaben",
                    value = CurrencyFormatter.format(uiState.monthlyExpense),
                    icon = Icons.Filled.TrendingDown,
                    iconTint = ExpenseRed,
                    subtitle = "Dieser Monat",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = onNavigateToAddTransaction,
                    label = { Text("+ Transaktion") },
                    leadingIcon = {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = onNavigateToAccounts,
                    label = { Text("Konten") },
                    leadingIcon = {
                        Icon(Icons.Outlined.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Letzte Transaktionen",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToTransactions) {
                    Text("Alle anzeigen")
                }
            }
        }

        // Recent Transactions
        if (uiState.recentTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.Receipt,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Noch keine Transaktionen",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tippe auf + um deine erste Transaktion hinzuzufügen",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.recentTransactions, key = { it.id }) { transaction ->
                val category = uiState.categories[transaction.categoryId]
                TransactionItem(
                    amount = transaction.amount,
                    type = transaction.type,
                    categoryName = category?.name ?: "Sonstiges",
                    categoryIcon = category?.icon ?: "MoreHoriz",
                    categoryColor = category?.color ?: 0xFF607D8B,
                    accountName = "",
                    date = transaction.date,
                    note = transaction.note
                )
            }
        }

        // Bottom spacer for FAB
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
