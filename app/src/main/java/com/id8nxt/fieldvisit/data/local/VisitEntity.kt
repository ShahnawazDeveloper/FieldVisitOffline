package com.id8nxt.fieldvisit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.id8nxt.fieldvisit.domain.model.SyncStatus
import com.id8nxt.fieldvisit.domain.model.Visit

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey val id: String,
    val shopName: String,
    val outcome: String,
    val note: String,
    val createdAt: Long,
    val syncStatus: String,
    val photoUri: String?
) {
    fun toDomain() = Visit(id, shopName, outcome, note, createdAt, SyncStatus.valueOf(syncStatus), photoUri)

    companion object {
        fun fromDomain(visit: Visit) = VisitEntity(
            visit.id, visit.shopName, visit.outcome, visit.note, visit.createdAt, visit.syncStatus.name, visit.photoUri
        )
    }
}
