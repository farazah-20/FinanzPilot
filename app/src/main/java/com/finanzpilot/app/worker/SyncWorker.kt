package com.finanzpilot.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finanzpilot.app.domain.BankSyncService
import com.finanzpilot.app.data.repository.AccountRepository
import com.finanzpilot.app.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Background worker that periodically syncs bank transactions.
 * Runs once per day via WorkManager.
 * In demo mode: imports demo transactions (skips already-imported ones via duplicate detection).
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val bankSyncService: BankSyncService,
    private val accountRepository: AccountRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val accounts = accountRepository.getAllAccounts().first()
            var totalImported = 0

            for (account in accounts) {
                val result = bankSyncService.syncDemoTransactions(account.id)
                totalImported += result.imported
            }

            if (totalImported > 0) {
                notificationHelper.showSyncComplete(totalImported, "Alle Konten")
            }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
