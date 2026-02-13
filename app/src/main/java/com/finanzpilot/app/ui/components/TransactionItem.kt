package com.finanzpilot.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finanzpilot.app.ui.theme.ExpenseRed
import com.finanzpilot.app.ui.theme.IncomeGreen
import com.finanzpilot.app.util.CurrencyFormatter
import com.finanzpilot.app.util.DateUtils

@Composable
fun TransactionItem(
    amount: Double,
    type: String,
    categoryName: String,
    categoryIcon: String,
    categoryColor: Long,
    accountName: String,
    date: Long,
    note: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(categoryColor).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(categoryIcon),
                    contentDescription = categoryName,
                    tint = Color(categoryColor),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = accountName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (note.isNotBlank()) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount + Date
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (type == "income") "+" else "-"}${CurrencyFormatter.format(amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (type == "income") IncomeGreen else ExpenseRed
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = DateUtils.getRelativeDate(date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "AttachMoney" -> Icons.Filled.AttachMoney
        "Work" -> Icons.Filled.Work
        "ShoppingCart" -> Icons.Filled.ShoppingCart
        "Restaurant" -> Icons.Filled.Restaurant
        "DirectionsCar" -> Icons.Filled.DirectionsCar
        "Home" -> Icons.Filled.Home
        "Bolt" -> Icons.Filled.Bolt
        "Wifi" -> Icons.Filled.Wifi
        "LocalHospital" -> Icons.Filled.LocalHospital
        "ShoppingBag" -> Icons.Filled.ShoppingBag
        "SportsEsports" -> Icons.Filled.SportsEsports
        "School" -> Icons.Filled.School
        "Security" -> Icons.Filled.Security
        "MoreHoriz" -> Icons.Filled.MoreHoriz
        "AccountBalance" -> Icons.Filled.AccountBalance
        "AccountBalanceWallet" -> Icons.Filled.AccountBalanceWallet
        "CreditCard" -> Icons.Filled.CreditCard
        "Savings" -> Icons.Filled.Savings
        else -> Icons.Filled.Category
    }
}
