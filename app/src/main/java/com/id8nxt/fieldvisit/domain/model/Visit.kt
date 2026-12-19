package com.id8nxt.fieldvisit.domain.model

enum class SyncStatus { PENDING, SYNCED }

data class Visit(
    val id: String,
    val shopName: String,
    val outcome: String,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus,
    val photoUri: String? = null
)
