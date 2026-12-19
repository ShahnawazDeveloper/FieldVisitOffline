package com.id8nxt.fieldvisit.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.id8nxt.fieldvisit.domain.usecase.SyncPendingVisits
import com.id8nxt.fieldvisit.domain.usecase.SyncPolicy
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class VisitSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val syncPendingVisits: SyncPendingVisits
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        syncPendingVisits()
        Result.success()
    } catch (error: Exception) {
        if (error is CancellationException) throw error
        if (SyncPolicy.shouldRetry(error)) Result.retry() else Result.failure()
    }
}
