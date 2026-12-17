package com.autoguide.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.autoguide.app.AutoGuideApp
import com.autoguide.app.util.NotificationHelper

class CatalogSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as AutoGuideApp
        val syncResult = app.carRepository.syncCatalogAndCountNew()

        return syncResult.fold(
            onSuccess = { newCarsCount ->
                if (newCarsCount > 0 && app.sessionManager.isNotificationsEnabled()) {
                    NotificationHelper.showNewCarsFound(applicationContext, newCarsCount)
                }
                Result.success()
            },
            onFailure = {
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        )
    }
}