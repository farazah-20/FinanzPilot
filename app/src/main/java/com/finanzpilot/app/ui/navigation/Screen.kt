package com.finanzpilot.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Dashboard : Screen(
        route = "dashboard",
        title = "Übersicht",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    )

    data object Transactions : Screen(
        route = "transactions",
        title = "Transaktionen",
        selectedIcon = Icons.Filled.Receipt,
        unselectedIcon = Icons.Outlined.Receipt
    )

    data object Budgets : Screen(
        route = "budgets",
        title = "Budgets",
        selectedIcon = Icons.Filled.PieChart,
        unselectedIcon = Icons.Outlined.PieChart
    )

    data object Statistics : Screen(
        route = "statistics",
        title = "Statistik",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    )

    data object Settings : Screen(
        route = "settings",
        title = "Mehr",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )

    // Non-bottom-nav screens
    data object AddTransaction : Screen(
        route = "add_transaction?id={id}",
        title = "Transaktion",
        selectedIcon = Icons.Filled.Add,
        unselectedIcon = Icons.Outlined.Add
    ) {
        fun createRoute(id: Long? = null): String =
            if (id != null) "add_transaction?id=$id" else "add_transaction?id=-1"
    }

    data object Accounts : Screen(
        route = "accounts",
        title = "Konten",
        selectedIcon = Icons.Filled.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance
    )

    data object BankConnection : Screen(
        route = "bank_connection",
        title = "Bank verbinden",
        selectedIcon = Icons.Filled.Link,
        unselectedIcon = Icons.Outlined.Link
    )

    companion object {
        val bottomNavItems = listOf(Dashboard, Transactions, Budgets, Statistics, Settings)
    }
}
