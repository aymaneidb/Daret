package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dish_votes")
data class DishVote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val dishId: Long,
    val userId: Long,
    val createdAt: Long = System.currentTimeMillis()
)
