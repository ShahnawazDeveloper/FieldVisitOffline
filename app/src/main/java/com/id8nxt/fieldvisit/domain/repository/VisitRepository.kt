package com.id8nxt.fieldvisit.domain.repository

import com.id8nxt.fieldvisit.domain.model.Visit
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    fun observeTodaysVisits(): Flow<List<Visit>>
    suspend fun addVisit(shopName: String, outcome: String, note: String, photoUri: String?)
    suspend fun syncPendingVisits()
}
