package com.example.data.dao

import androidx.room.*
import com.example.data.model.RotationAdjustment
import com.example.data.model.RotationItem
import kotlinx.coroutines.flow.Flow

@Dao
interface RotationDao {
    @Query("SELECT * FROM rotation ORDER BY position ASC")
    fun getRotationQueue(): Flow<List<RotationItem>>

    @Query("SELECT * FROM rotation ORDER BY position ASC")
    suspend fun getRotationQueueList(): List<RotationItem>

    @Query("SELECT * FROM rotation WHERE userId = :userId LIMIT 1")
    suspend fun getRotationForUser(userId: Long): RotationItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRotationItem(item: RotationItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRotationItems(items: List<RotationItem>)

    @Update
    suspend fun updateRotationItem(item: RotationItem)

    @Update
    suspend fun updateRotationItems(items: List<RotationItem>)

    @Query("DELETE FROM rotation WHERE userId = :userId")
    suspend fun deleteRotationItemForUser(userId: Long)

    @Query("DELETE FROM rotation")
    suspend fun clearRotationQueue()

    // Adjustment logs
    @Query("SELECT * FROM rotation_adjustments ORDER BY createdAt DESC")
    fun getAllAdjustments(): Flow<List<RotationAdjustment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustment(adjustment: RotationAdjustment): Long
}
