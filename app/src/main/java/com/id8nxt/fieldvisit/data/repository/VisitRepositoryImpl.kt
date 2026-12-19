package com.id8nxt.fieldvisit.data.repository

import com.id8nxt.fieldvisit.data.local.VisitDao
import com.id8nxt.fieldvisit.data.local.VisitEntity
import com.id8nxt.fieldvisit.data.remote.VisitRemoteDataSource
import com.id8nxt.fieldvisit.domain.model.SyncStatus
import com.id8nxt.fieldvisit.domain.model.Visit
import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VisitRepositoryImpl @Inject constructor(
    private val dao: VisitDao,
    private val remote: VisitRemoteDataSource
) : VisitRepository {
    override fun observeTodaysVisits(): Flow<List<Visit>> = dao.observeFrom(startOfToday()).map { rows ->
        rows.map(VisitEntity::toDomain)
    }

    override suspend fun addVisit(shopName: String, outcome: String, note: String, photoUri: String?) {
        dao.insert(
            VisitEntity.fromDomain(
                Visit(UUID.randomUUID().toString(), shopName, outcome, note, System.currentTimeMillis(), SyncStatus.PENDING, photoUri)
            )
        )
    }

    override suspend fun syncPendingVisits() {
        dao.pending().forEach { row ->
            val visit = row.toDomain()
            remote.upload(visit)
            dao.markSynced(visit.id)
        }
    }

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
