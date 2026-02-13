package com.finanzpilot.app.ui.screens.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanzpilot.app.ui.components.*
import com.finanzpilot.app.ui.theme.*
import com.finanzpilot.app.util.CurrencyFormatter
import com.finanzpilot.app.util.DateUtils

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Statistik",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        // Summary cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Einnahmen",
                value = CurrencyFormatter.format(uiState.totalIncome),
                icon = Icons.Filled.TrendingUp,
                iconTint = IncomeGreen,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Ausgaben",
                value = CurrencyFormatter.format(uiState.totalExpense),
                icon = Icons.Filled.TrendingDown,
                iconTint = ExpenseRed,
                modifier = Modifier.weight(1f)
            )
        }

        // Balance card
        val balance = uiState.totalIncome - uiState.totalExpense
        StatCard(
            title = "Bilanz diesen Monat",
            value = CurrencyFormatter.format(balance),
            icon = if (balance >= 0) Icons.Filled.SentimentSatisfied else Icons.Filled.SentimentDissatisfied,
            iconTint = if (balance >= 0) IncomeGreen else ExpenseRed,
            subtitle = if (balance >= 0) "Du sparst Geld! 🎉" else "Ausgaben übersteigen Einnahmen",
            modifier = Modifier.fillMaxWidth()
        )

        // Tab selector
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Nach Kategorie", modifier = Modifier.padding(12.dp))
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Monatlich", modifier = Modifier.padding(12.dp))
            }
        }

        when (selectedTab) {
            0 -> {
                // Donut Chart
                if (uiState.categorySpending.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.PieChart, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Keine Ausgaben-Daten", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        DonutChart(
                            data = uiState.categorySpending.mapIndexed { index, spending ->
                                DonutChartData(
                                    label = spending.categoryName,
                                    value = spending.totalAmount.toFloat(),
                                    color = ChartColors[index % ChartColors.size]
                                )
                            },
                            centerText = CurrencyFormatter.format(uiState.totalExpense),
                            centerSubText = "Gesamt",
                            modifier = Modifier.padding(20.dp).fillMaxWidth()
                        )
                    }
                }
            }
            1 -> {
                // Bar Chart
                if (uiState.monthlyTotals.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.BarChart, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Keine monatlichen Daten", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        BarChart(
                            data = uiState.monthlyTotals.map { monthly ->
                                BarChartData(
                                    label = DateUtils.formatShortMonth(monthly.month),
                                    income = monthly.totalIncome.toFloat(),
                                    expense = monthly.totalExpense.toFloat()
                                )
                            },
                            modifier = Modifier.padding(20.dp).fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}
