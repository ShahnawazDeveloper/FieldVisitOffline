package com.id8nxt.fieldvisit.domain.usecase

import com.id8nxt.fieldvisit.domain.model.Visit
import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AddVisitTest {
    @Test
    fun trimsUserInputAndPassesPhotoUriToRepository() = runBlocking {
        val repository = RecordingVisitRepository()
        val useCase = AddVisit(repository)

        useCase("  Corner Shop  ", "  Order placed ", " Call next week  ", "content://photo/1")

        assertEquals("Corner Shop", repository.shopName)
        assertEquals("Order placed", repository.outcome)
        assertEquals("Call next week", repository.note)
        assertEquals("content://photo/1", repository.photoUri)
    }

    private class RecordingVisitRepository : VisitRepository {
        var shopName: String = ""
        var outcome: String = ""
        var note: String = ""
        var photoUri: String? = null

        override fun observeTodaysVisits(): Flow<List<Visit>> = emptyFlow()
        override suspend fun addVisit(shopName: String, outcome: String, note: String, photoUri: String?) {
            this.shopName = shopName
            this.outcome = outcome
            this.note = note
            this.photoUri = photoUri
        }
        override suspend fun syncPendingVisits() = Unit
    }
}
