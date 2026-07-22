package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val profileImage: String,
    val phoneNumber: String,
    val whatsappNumber: String,
    val email: String = "",
    val active: Boolean = true,
    val unavailableUntil: Long? = null,
    val foodPreferences: String = "",
    val allergies: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
