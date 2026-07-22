package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_photos")
data class EventPhoto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val imageUrl: String,
    val caption: String = "",
    val uploadedBy: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
