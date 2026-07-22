package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val slug: String,
    val hostUserId: Long,
    val coHostUserId: Long? = null,
    val eventType: String = "lunch", // lunch, dinner, brunch, barbecue, tea, other
    val date: String, // YYYY-MM-DD
    val startTime: String, // HH:mm
    val endTime: String = "",
    val venueName: String,
    val address: String,
    val googleMapsUrl: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val description: String = "",
    val coverImage: String = "",
    val guestLimit: Int? = null,
    val dressCode: String = "",
    val status: String = "confirmed", // draft, confirmed, completed, postponed, cancelled
    val publicLinkEnabled: Boolean = true,
    val dessertPenaltyEnabled: Boolean = true,
    val drinksNotes: String = "",
    val dessertsNotes: String = "",
    val specialInstructions: String = "",
    val rating: Float? = null,
    val totalCost: Double? = null,
    val costPerPerson: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
