package net.meekorah.hermes.util.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import net.meekorah.hermes.App
import net.meekorah.hermes.domain.enums.BackupType
import net.meekorah.hermes.util.BackupHelper
import net.meekorah.hermes.util.Preferences
import java.util.concurrent.TimeUnit

class BackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as App
        if (Preferences.getBackupType() == BackupType.NONE) return Result.success()
        BackupHelper.backup(applicationContext, app.deviceContactsRepository)
        return Result.success()
    }

    companion object {
        private const val workerName = "BackupWorker"

        fun enqueue(context: Context, force: Boolean = false) {
            val delayInHours = Preferences.getString(Preferences.backupIntervalKey, "12")
                .orEmpty().toLong()
            val request = PeriodicWorkRequestBuilder<BackupWorker>(delayInHours, TimeUnit.HOURS)
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    workerName,
                    if (force) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                    request.build()
                )
        }
    }
}
