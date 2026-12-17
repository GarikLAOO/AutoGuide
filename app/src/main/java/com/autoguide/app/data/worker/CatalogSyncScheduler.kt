package com.autoguide.app.data.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object CatalogSyncScheduler {

    const val UNIQUE_SYNC_WORK_NAME = "autoguide_periodic_catalog_sync"

    fun syncSchedule(
        context: Context,
        notificationsEnabled: Boolean,
        wifiOnlyAutoSync: Boolean
    ) {
        val workManager = WorkManager.getInstance(context)

        if (!notificationsEnabled && !wifiOnlyAutoSync) {
            workManager.cancelUniqueWork(UNIQUE_SYNC_WORK_NAME)
            return
        }

        val networkType = if (wifiOnlyAutoSync) {
            NetworkType.UNMETERED
        } else {
            NetworkType.CONNECTED
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(networkType)
            .build()

        val request = PeriodicWorkRequestBuilder<CatalogSyncWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    /**
     * Разовий запуск перевірки у фоні (зручно для тестування та демонстрації на захисті).
     */
    fun runImmediateCheck(context: Context, wifiOnly: Boolean) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
            .build()

        val oneTimeRequest = OneTimeWorkRequestBuilder<CatalogSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(oneTimeRequest)
    }
}