package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_dishes")
data class EventDish(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val dishId: Long,
    val dishType: String = "main", // starter, main, side, dessert, drink
    val quantity: Int = 1,
    val notes: String = ""
)
