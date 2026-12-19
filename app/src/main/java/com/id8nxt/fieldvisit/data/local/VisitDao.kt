package com.id8nxt.fieldvisit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE createdAt >= :startOfDay ORDER BY createdAt DESC")
    fun observeFrom(startOfDay: Long): Flow<List<VisitEntity>>

    @Query("SELECT * FROM visits WHERE syncStatus = 'PENDING' ORDER BY createdAt ASC")
    suspend fun pending(): List<VisitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(visit: VisitEntity)

    @Query("UPDATE visits SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: String)
}
