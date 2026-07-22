package com.example.repository

import com.example.data.dao.*
import com.example.data.database.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class DournaRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val rotationDao = database.rotationDao()
    private val eventDao = database.eventDao()
    private val dishDao = database.dishDao()
    private val attendanceDao = database.attendanceDao()
    private val suggestionDao = database.suggestionDao()
    private val dishVoteDao = database.dishVoteDao()

    // Suggestions
    val allSuggestions: Flow<List<Suggestion>> = suggestionDao.getAllSuggestions()

    suspend fun countDishSuggestionsByUser(userId: Long): Int =
        suggestionDao.countDishSuggestionsByUser(userId)

    suspend fun insertSuggestion(suggestion: Suggestion): Long =
        suggestionDao.insertSuggestion(suggestion)

    suspend fun updateSuggestion(suggestion: Suggestion) =
        suggestionDao.updateSuggestion(suggestion)

    suspend fun deleteSuggestion(suggestion: Suggestion) =
        suggestionDao.deleteSuggestion(suggestion)

    // Dish Votes
    val allDishVotes: Flow<List<DishVote>> = dishVoteDao.getAllVotes()

    fun getDishVotesForEvent(eventId: Long): Flow<List<DishVote>> =
        dishVoteDao.getVotesForEvent(eventId)

    suspend fun toggleDishVote(eventId: Long, dishId: Long, userId: Long) {
        val existing = dishVoteDao.getVote(eventId, dishId, userId)
        if (existing != null) {
            dishVoteDao.deleteVote(eventId, dishId, userId)
        } else {
            dishVoteDao.insertVote(DishVote(eventId = eventId, dishId = dishId, userId = userId))
        }
    }

    // Users / Members
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val activeUsers: Flow<List<User>> = userDao.getActiveUsers()

    suspend fun getUserById(userId: Long): User? = userDao.getUserById(userId)

    suspend fun insertUser(user: User): Long {
        val newUserId = userDao.insertUser(user)
        // Add user to end of rotation queue
        val currentQueue = rotationDao.getRotationQueueList()
        val nextPos = (currentQueue.maxOfOrNull { it.position } ?: 0) + 1
        rotationDao.insertRotationItem(
            RotationItem(userId = newUserId, position = nextPos)
        )
        return newUserId
    }

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
        val rotationItem = rotationDao.getRotationForUser(user.id)
        if (rotationItem != null) {
            // Re-index remaining queue
            val currentQueue = rotationDao.getRotationQueueList().filter { it.userId != user.id }
            reorderRotationQueue(currentQueue.map { it.userId }, "Member deleted", "Admin")
        }
    }

    // Rotation
    val rotationQueue: Flow<List<RotationItem>> = rotationDao.getRotationQueue()
    val rotationAdjustments: Flow<List<RotationAdjustment>> = rotationDao.getAllAdjustments()

    suspend fun reorderRotationQueue(userIdListInOrder: List<Long>, reason: String, changedBy: String) {
        val currentQueue = rotationDao.getRotationQueueList().associateBy { it.userId }
        val updatedItems = userIdListInOrder.mapIndexed { index, uId ->
            val existing = currentQueue[uId] ?: RotationItem(userId = uId, position = index + 1)
            existing.copy(position = index + 1, updatedAt = System.currentTimeMillis())
        }
        rotationDao.insertRotationItems(updatedItems)

        rotationDao.insertAdjustment(
            RotationAdjustment(
                affectedUserId = userIdListInOrder.firstOrNull() ?: 0,
                previousPosition = 1,
                newPosition = 1,
                adjustmentType = "reorder",
                reason = reason,
                changedBy = changedBy
            )
        )
    }

    suspend fun adjustRotationTurn(
        userId: Long,
        adjustmentType: String, // skip, postpone, exchange, reassign, reset
        reason: String,
        targetUserId: Long? = null,
        changedBy: String = "Admin"
    ) {
        val queue = rotationDao.getRotationQueueList().sortedBy { it.position }.toMutableList()
        val targetIndex = queue.indexOfFirst { it.userId == userId }
        if (targetIndex == -1) return

        val prevPos = queue[targetIndex].position

        when (adjustmentType) {
            "skip" -> {
                // Move this person to the end of the queue
                val item = queue.removeAt(targetIndex)
                queue.add(item)
            }
            "postpone" -> {
                // Move down by 1 position
                if (targetIndex < queue.size - 1) {
                    val item = queue.removeAt(targetIndex)
                    queue.add(targetIndex + 1, item)
                }
            }
            "exchange" -> {
                if (targetUserId != null) {
                    val otherIndex = queue.indexOfFirst { it.userId == targetUserId }
                    if (otherIndex != -1) {
                        val tempPos = queue[targetIndex].position
                        queue[targetIndex] = queue[targetIndex].copy(position = queue[otherIndex].position)
                        queue[otherIndex] = queue[otherIndex].copy(position = tempPos)
                    }
                }
            }
            "reset" -> {
                // Reset queue according to user IDs ascending
                queue.sortBy { it.userId }
            }
        }

        // Re-index position values 1..N
        val reindexed = queue.mapIndexed { idx, rot ->
            rot.copy(position = idx + 1, updatedAt = System.currentTimeMillis())
        }
        rotationDao.insertRotationItems(reindexed)

        val newPos = reindexed.firstOrNull { it.userId == userId }?.position ?: prevPos
        rotationDao.insertAdjustment(
            RotationAdjustment(
                affectedUserId = userId,
                previousPosition = prevPos,
                newPosition = newPos,
                adjustmentType = adjustmentType,
                reason = reason,
                changedBy = changedBy
            )
        )
    }

    // Events
    val allEvents: Flow<List<Event>> = eventDao.getAllEvents()
    val completedEvents: Flow<List<Event>> = eventDao.getCompletedEvents()
    val upcomingEvents: Flow<List<Event>> = eventDao.getUpcomingEvents()

    fun getNextUpcomingEvent(): Flow<Event?> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = sdf.format(Date())
        return eventDao.getNextUpcomingEvent(currentDate)
    }

    suspend fun getEventById(eventId: Long): Event? = eventDao.getEventById(eventId)
    fun getEventByIdFlow(eventId: Long): Flow<Event?> = eventDao.getEventByIdFlow(eventId)
    suspend fun getEventBySlug(slug: String): Event? = eventDao.getEventBySlug(slug)
    fun getEventBySlugFlow(slug: String): Flow<Event?> = eventDao.getEventBySlugFlow(slug)

    suspend fun saveEvent(
        event: Event,
        selectedDishIds: List<Long>,
        customDishNames: List<String> = emptyList()
    ): Long {
        val eventId = eventDao.insertEvent(event)

        // Clear existing dishes mapping & re-insert
        eventDao.deleteEventDishes(eventId)
        val dishMappings = selectedDishIds.map { dishId ->
            EventDish(eventId = eventId, dishId = dishId, dishType = "main")
        }
        if (dishMappings.isNotEmpty()) {
            eventDao.insertEventDishes(dishMappings)
        }

        // Add custom dishes if any
        for (customDish in customDishNames) {
            if (customDish.isNotBlank()) {
                val customId = dishDao.insertDish(
                    Dish(
                        nameFr = customDish,
                        category = "main",
                        description = "Custom dish for event #${event.title}"
                    )
                )
                eventDao.insertEventDish(EventDish(eventId = eventId, dishId = customId))
            }
        }

        return eventId
    }

    suspend fun updateEventStatus(eventId: Long, newStatus: String) {
        val event = eventDao.getEventById(eventId) ?: return
        val updated = event.copy(status = newStatus, updatedAt = System.currentTimeMillis())
        eventDao.updateEvent(updated)

        // Business rule: If event completed, advance rotation automatically
        if (newStatus == "completed") {
            val hostUserId = event.hostUserId
            val rotItem = rotationDao.getRotationForUser(hostUserId)
            if (rotItem != null) {
                // Update host's last hosted date & count
                rotationDao.updateRotationItem(
                    rotItem.copy(
                        lastHostedAt = System.currentTimeMillis(),
                        hostedCount = rotItem.hostedCount + 1,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                // Move completed host to end of active queue
                adjustRotationTurn(
                    userId = hostUserId,
                    adjustmentType = "skip",
                    reason = "Completed event: ${event.title}",
                    changedBy = "System (Auto Rotation)"
                )
            }
        }
    }

    suspend fun duplicateEvent(eventId: Long): Long {
        val original = eventDao.getEventById(eventId) ?: return 0L
        val originalDishes = eventDao.getEventDishesList(eventId)

        val newSlug = "ev-copy-${System.currentTimeMillis() % 10000}"
        val copy = original.copy(
            id = 0,
            title = "Copy of ${original.title}",
            slug = newSlug,
            status = "draft",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val newId = eventDao.insertEvent(copy)

        val newDishes = originalDishes.map { it.copy(id = 0, eventId = newId) }
        eventDao.insertEventDishes(newDishes)

        return newId
    }

    suspend fun deleteEvent(event: Event) {
        eventDao.deleteEvent(event)
        attendanceDao.deleteAttendanceForEvent(event.id)
        eventDao.deleteEventDishes(event.id)
    }

    // Dishes
    val allDishes: Flow<List<Dish>> = dishDao.getAllDishes()

    fun getDishesByCategory(category: String): Flow<List<Dish>> = dishDao.getDishesByCategory(category)

    suspend fun getDishesForEvent(eventId: Long): List<Dish> {
        val mappings = eventDao.getEventDishesList(eventId)
        if (mappings.isEmpty()) return emptyList()
        return dishDao.getDishesByIds(mappings.map { it.dishId })
    }

    fun getEventDishesFlow(eventId: Long): Flow<List<EventDish>> = eventDao.getEventDishes(eventId)

    suspend fun insertDish(dish: Dish): Long = dishDao.insertDish(dish)
    suspend fun updateDish(dish: Dish) = dishDao.updateDish(dish)

    // Attendance
    val allAttendance: Flow<List<Attendance>> = attendanceDao.getAllAttendance()

    fun getAttendanceForEvent(eventId: Long): Flow<List<Attendance>> = attendanceDao.getAttendanceForEvent(eventId)

    suspend fun submitAttendance(
        eventId: Long,
        userId: Long,
        response: String,
        additionalGuests: Int = 0,
        dietaryNote: String = "",
        message: String = ""
    ) {
        val existing = attendanceDao.getUserAttendance(eventId, userId)
        val attendance = existing?.copy(
            response = response,
            additionalGuests = additionalGuests,
            dietaryNote = dietaryNote,
            message = message,
            respondedAt = System.currentTimeMillis()
        ) ?: Attendance(
            eventId = eventId,
            userId = userId,
            response = response,
            additionalGuests = additionalGuests,
            dietaryNote = dietaryNote,
            message = message,
            respondedAt = System.currentTimeMillis()
        )
        attendanceDao.insertOrUpdateAttendance(attendance)
    }

    // Event Photos
    fun getEventPhotos(eventId: Long): Flow<List<EventPhoto>> = eventDao.getEventPhotos(eventId)
    suspend fun addEventPhoto(photo: EventPhoto) = eventDao.insertEventPhoto(photo)
}
