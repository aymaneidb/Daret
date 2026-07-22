package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val userId: Long,
    val response: String = "unanswered", // present, absent, maybe, unanswered
    val additionalGuests: Int = 0,
    val dietaryNote: String = "",
    val message: String = "",
    val respondedAt: Long = System.currentTimeMillis()
)
