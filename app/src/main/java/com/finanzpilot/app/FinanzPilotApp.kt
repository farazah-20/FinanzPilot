package com.finanzpilot.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.*
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class FinanzPilotApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        setupPeriodicWorkers()
    }

    private fun setupPeriodicWorkers() {
        val workManager = WorkManager.getInstance(this)

        // Bank Sync Worker – every 24 hours
        val syncRequest = PeriodicWorkRequestBuilder<com.finanzpilot.app.worker.SyncWorker>(
            24, TimeUnit.HOURS
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        ).setInitialDelay(1, TimeUnit.HOURS)
        .build()

        workManager.enqueueUniquePeriodicWork(
            "bank_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )

        // Recurring Transaction Worker – every 24 hours
        val recurringRequest = PeriodicWorkRequestBuilder<com.finanzpilot.app.worker.RecurringTransactionWorker>(
            24, TimeUnit.HOURS
        ).setInitialDelay(30, TimeUnit.MINUTES)
        .build()

        workManager.enqueueUniquePeriodicWork(
            "recurring_transactions",
            ExistingPeriodicWorkPolicy.KEEP,
            recurringRequest
        )

        // Budget Check Worker – every 6 hours
        val budgetRequest = PeriodicWorkRequestBuilder<com.finanzpilot.app.worker.BudgetCheckWorker>(
            6, TimeUnit.HOURS
        ).setInitialDelay(15, TimeUnit.MINUTES)
        .build()

        workManager.enqueueUniquePeriodicWork(
            "budget_check",
            ExistingPeriodicWorkPolicy.KEEP,
            budgetRequest
        )
    }
}
