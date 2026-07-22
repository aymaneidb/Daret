package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "suggestions")
data class Suggestion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val userName: String,
    val eventId: Long? = null,
    val eventTitle: String? = null,
    val type: String, // "date_change", "location_change", "absence", "dish_suggestion", "extra_dish_request"
    val title: String,
    val description: String,
    val suggestedValue: String = "", // e.g. "2026-09-15" or "Chez Mehdi" or "Tanjia Marrakchia"
    val status: String = "pending", // "pending", "approved", "rejected"
    val createdAt: Long = System.currentTimeMillis()
)
