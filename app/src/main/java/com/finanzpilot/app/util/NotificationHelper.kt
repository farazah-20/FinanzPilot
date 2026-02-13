package com.finanzpilot.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.finanzpilot.app.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles all app notifications: budget warnings, sync updates, spending alerts.
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_BUDGET = "budget_alerts"
        const val CHANNEL_SYNC = "bank_sync"
        const val CHANNEL_SPENDING = "spending_alerts"
        const val CHANNEL_RECURRING = "recurring_transactions"

        const val NOTIFICATION_BUDGET_WARNING = 1001
        const val NOTIFICATION_BUDGET_EXCEEDED = 1002
        const val NOTIFICATION_SYNC_COMPLETE = 2001
        const val NOTIFICATION_LARGE_EXPENSE = 3001
        const val NOTIFICATION_RECURRING = 4001
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val budgetChannel = NotificationChannel(
            CHANNEL_BUDGET, "Budget-Warnungen",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Benachrichtigungen wenn Budgets fast erreicht oder überschritten sind" }

        val syncChannel = NotificationChannel(
            CHANNEL_SYNC, "Bank-Synchronisation",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Updates zur automatischen Bank-Synchronisation" }

        val spendingChannel = NotificationChannel(
            CHANNEL_SPENDING, "Ausgaben-Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Warnungen bei ungewöhnlich hohen Ausgaben" }

        val recurringChannel = NotificationChannel(
            CHANNEL_RECURRING, "Wiederkehrende Buchungen",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Benachrichtigungen über automatisch erstellte Buchungen" }

        manager.createNotificationChannels(
            listOf(budgetChannel, syncChannel, spendingChannel, recurringChannel)
        )
    }

    private fun getMainIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showBudgetWarning(categoryName: String, percent: Int, spent: String, limit: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Budget-Warnung: $categoryName")
            .setContentText("$percent% erreicht ($spent von $limit)")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Du hast bereits $percent% deines $categoryName-Budgets ausgegeben.\n$spent von $limit verwendet."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_BUDGET_WARNING + categoryName.hashCode(), notification)
    }

    fun showBudgetExceeded(categoryName: String, spent: String, limit: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 Budget überschritten: $categoryName")
            .setContentText("$spent ausgegeben (Limit: $limit)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_BUDGET_EXCEEDED + categoryName.hashCode(), notification)
    }

    fun showSyncComplete(imported: Int, accountName: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SYNC)
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setContentTitle("✅ Bank-Sync abgeschlossen")
            .setContentText("$imported neue Transaktionen für $accountName importiert")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_SYNC_COMPLETE, notification)
    }

    fun showLargeExpenseAlert(amount: String, merchant: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SPENDING)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("💸 Große Ausgabe erkannt")
            .setContentText("$amount bei $merchant")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_LARGE_EXPENSE, notification)
    }

    fun showRecurringBooked(count: Int, totalAmount: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_RECURRING)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("🔄 Wiederkehrende Buchungen")
            .setContentText("$count Buchungen automatisch erstellt ($totalAmount)")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_RECURRING, notification)
    }
}
