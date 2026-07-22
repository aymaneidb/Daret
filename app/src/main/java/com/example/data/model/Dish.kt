package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dishes")
data class Dish(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nameFr: String,
    val nameAr: String = "",
    val category: String, // starter, main, side, dessert, drink
    val description: String = "",
    val image: String = "",
    val dietaryTags: String = "", // comma-separated e.g. "vegetarian,gluten-free"
    val servingSize: String = "6-8 persons",
    val popularityScore: Int = 5,
    val timesServed: Int = 0,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
