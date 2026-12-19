package com.id8nxt.fieldvisit.data.repository

import com.id8nxt.fieldvisit.data.local.VisitDao
import com.id8nxt.fieldvisit.data.local.VisitEntity
import com.id8nxt.fieldvisit.data.remote.VisitRemoteDataSource
import com.id8nxt.fieldvisit.domain.model.SyncStatus
import com.id8nxt.fieldvisit.domain.model.Visit
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitRepositoryImplTest {
    @Test
    fun addVisitStoresFieldsAsPendingAndKeepsOptionalPhoto() = runBlocking {
        val dao = InMemoryVisitDao()
        val repository = VisitRepositoryImpl(dao, RecordingRemote())

        repository.addVisit("Corner Shop", "Order placed", "Call next week", "content://photo/1")

        val saved = dao.all().single()
        assertEquals("Corner Shop", saved.shopName)
        assertEquals("Order placed", saved.outcome)
        assertEquals("Call next week", saved.note)
        assertEquals("PENDING", saved.syncStatus)
        assertEquals("content://photo/1", saved.photoUri)
        assertTrue(saved.id.isNotBlank())
    }

    @Test
    fun addVisitWorksWithoutPhoto() = runBlocking {
        val dao = InMemoryVisitDao()
        val repository = VisitRepositoryImpl(dao, RecordingRemote())

        repository.addVisit("Corner Shop", "No order", "", null)

        assertNull(dao.all().single().photoUri)
    }

    @Test
    fun observeTodaysVisitsFiltersOlderRowsAndMapsStatus() = runBlocking {
        val now = System.currentTimeMillis()
        val dao = InMemoryVisitDao(
            listOf(
                entity("today", now, "SYNCED"),
                entity("old", now - 48 * 60 * 60 * 1000L, "PENDING")
            )
        )
        val repository = VisitRepositoryImpl(dao, RecordingRemote())

        val result = repository.observeTodaysVisits().first()

        assertEquals(listOf("today"), result.map(Visit::id))
        assertEquals(SyncStatus.SYNCED, result.single().syncStatus)
    }

    @Test
    fun successfulSyncMarksEachVisitSynced() = runBlocking {
        val dao = InMemoryVisitDao(listOf(entity("first", 1L), entity("second", 2L)))
        val remote = RecordingRemote()
        val repository = VisitRepositoryImpl(dao, remote)

        repository.syncPendingVisits()

        assertEquals(listOf("first", "second"), remote.uploaded.map(Visit::id))
        assertTrue(dao.all().all { it.syncStatus == "SYNCED" })
        assertTrue(dao.pending().isEmpty())
    }

    @Test
    fun failedUploadLeavesVisitPendingForWorkManagerRetry() = runBlocking {
        val dao = InMemoryVisitDao(listOf(entity("first", 1L), entity("fails", 2L), entity("later", 3L)))
        val remote = RecordingRemote(failOnId = "fails")
        val repository = VisitRepositoryImpl(dao, remote)

        try {
            repository.syncPendingVisits()
            throw AssertionError("Expected upload to fail")
        } catch (_: IOException) {
            // The worker maps this retryable failure to Result.retry().
        }

        assertEquals(listOf("first", "fails"), remote.uploaded.map(Visit::id))
        assertEquals(listOf("fails", "later"), dao.pending().map(VisitEntity::id))
        assertEquals("SYNCED", dao.all().first { it.id == "first" }.syncStatus)
    }

    @Test
    fun syncWithNoPendingVisitsDoesNotCallRemote() = runBlocking {
        val remote = RecordingRemote()
        VisitRepositoryImpl(InMemoryVisitDao(), remote).syncPendingVisits()

        assertTrue(remote.uploaded.isEmpty())
    }

    private class InMemoryVisitDao(initial: List<VisitEntity> = emptyList()) : VisitDao {
        private val rows = MutableStateFlow(initial)

        override fun observeFrom(startOfDay: Long): Flow<List<VisitEntity>> = rows.map { visits ->
            visits.filter { it.createdAt >= startOfDay }.sortedByDescending(VisitEntity::createdAt)
        }

        override suspend fun pending(): List<VisitEntity> = rows.value
            .filter { it.syncStatus == "PENDING" }
            .sortedBy(VisitEntity::createdAt)

        override suspend fun insert(visit: VisitEntity) {
            rows.value = rows.value.filterNot { it.id == visit.id } + visit
        }

        override suspend fun markSynced(id: String) {
            rows.value = rows.value.map { if (it.id == id) it.copy(syncStatus = "SYNCED") else it }
        }

        fun all(): List<VisitEntity> = rows.value
    }

    private class RecordingRemote(private val failOnId: String? = null) : VisitRemoteDataSource {
        val uploaded = mutableListOf<Visit>()

        override suspend fun upload(visit: Visit) {
            uploaded += visit
            if (visit.id == failOnId) throw IOException("network unavailable")
        }
    }

    private companion object {
        fun entity(id: String, createdAt: Long, syncStatus: String = "PENDING") = VisitEntity(
            id = id,
            shopName = "Shop $id",
            outcome = "Visited",
            note = "",
            createdAt = createdAt,
            syncStatus = syncStatus,
            photoUri = null
        )
    }
}
