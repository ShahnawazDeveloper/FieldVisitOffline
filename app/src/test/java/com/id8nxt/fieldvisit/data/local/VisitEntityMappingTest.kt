package com.id8nxt.fieldvisit.data.local

import com.id8nxt.fieldvisit.domain.model.SyncStatus
import com.id8nxt.fieldvisit.domain.model.Visit
import org.junit.Assert.assertEquals
import org.junit.Test

class VisitEntityMappingTest {
    @Test
    fun capturedPhotoUriSurvivesLocalEntityMapping() {
        val visit = sampleVisit(photoUri = "content://com.id8nxt.fieldvisit.fileprovider/visit_photos/shop.jpg")

        val restored = VisitEntity.fromDomain(visit).toDomain()

        assertEquals(visit, restored)
        assertEquals(visit.photoUri, restored.photoUri)
    }

    @Test
    fun photoRemainsOptionalForVisitsWithoutAnAttachment() {
        val visit = sampleVisit(photoUri = null)

        val restored = VisitEntity.fromDomain(visit).toDomain()

        assertEquals(visit, restored)
        assertEquals(null, restored.photoUri)
    }

    private fun sampleVisit(photoUri: String?) = Visit(
        id = "visit-1",
        shopName = "Corner Shop",
        outcome = "Order placed",
        note = "Restock next week",
        createdAt = 1_700_000_000_000,
        syncStatus = SyncStatus.PENDING,
        photoUri = photoUri
    )
}
