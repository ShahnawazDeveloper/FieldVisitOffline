package com.id8nxt.fieldvisit.domain.usecase

import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import javax.inject.Inject

class SyncPendingVisits @Inject constructor(private val repository: VisitRepository) {
    suspend operator fun invoke() = repository.syncPendingVisits()
}
