package com.id8nxt.fieldvisit.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.id8nxt.fieldvisit.domain.sync.VisitSyncScheduler
import com.id8nxt.fieldvisit.worker.VisitSyncWorker
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

class WorkManagerVisitSyncScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) : VisitSyncScheduler {
    override fun scheduleSync() {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    private companion object { const val SYNC_WORK_NAME = "visit-sync" }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncSchedulerModule {
    @Binds @Singleton abstract fun bindSyncScheduler(impl: WorkManagerVisitSyncScheduler): VisitSyncScheduler
}
