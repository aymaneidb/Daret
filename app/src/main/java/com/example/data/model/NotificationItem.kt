package com.example.data.model

import java.util.UUID

enum class NotificationType {
    NEW_EVENT,
    MENU_UPDATED,
    ROTATION_CHANGE,
    GUEST_RSVP,
    GENERAL
}

data class NotificationItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: NotificationType = NotificationType.GENERAL,
    val isRead: Boolean = false,
    val eventId: Long? = null,
    val eventSlug: String? = null
)
