package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rotation_adjustments")
data class RotationAdjustment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val affectedUserId: Long,
    val previousPosition: Int,
    val newPosition: Int,
    val adjustmentType: String, // skip, postpone, exchange, reassign, reorder, reset
    val reason: String,
    val changedBy: String = "Admin",
    val createdAt: Long = System.currentTimeMillis()
)
