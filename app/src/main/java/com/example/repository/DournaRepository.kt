package com.example.repository

import androidx.room.withTransaction
import com.example.data.database.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    // Dish votes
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

    // Users / members
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val activeUsers: Flow<List<User>> = userDao.getActiveUsers()

    suspend fun getUserById(userId: Long): User? = userDao.getUserById(userId)

    suspend fun insertUser(user: User): Long = database.withTransaction {
        val newUserId = userDao.insertUser(user)
        val currentQueue = rotationDao.getRotationQueueList()
        val nextPosition = (currentQueue.maxOfOrNull { it.position } ?: 0) + 1
        rotationDao.insertRotationItem(
            RotationItem(userId = newUserId, position = nextPosition)
        )
        newUserId
    }

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun deleteUser(user: User) = database.withTransaction {
        val remainingQueue = rotationDao.getRotationQueueList()
            .filterNot { it.userId == user.id }
            .sortedBy { it.position }

        rotationDao.deleteRotationItemForUser(user.id)
        userDao.deleteUser(user)
        persistRotationQueue(remainingQueue)

        rotationDao.insertAdjustment(
            RotationAdjustment(
                affectedUserId = user.id,
                previousPosition = 0,
                newPosition = 0,
                adjustmentType = "member_deleted",
                reason = "Membre supprimé de la rotation",
                changedBy = "Admin"
            )
        )
    }

    // Rotation
    val rotationQueue: Flow<List<RotationItem>> = rotationDao.getRotationQueue()
    val rotationAdjustments: Flow<List<RotationAdjustment>> = rotationDao.getAllAdjustments()

    private suspend fun persistRotationQueue(queue: List<RotationItem>) {
        val reindexed = queue.mapIndexed { index, item ->
            item.copy(position = index + 1, updatedAt = System.currentTimeMillis())
        }
        rotationDao.clearRotationQueue()
        if (reindexed.isNotEmpty()) rotationDao.insertRotationItems(reindexed)
    }

    suspend fun reorderRotationQueue(
        userIdListInOrder: List<Long>,
        reason: String,
        changedBy: String
    ) = database.withTransaction {
        val currentQueue = rotationDao.getRotationQueueList().associateBy { it.userId }
        val updatedItems = userIdListInOrder.distinct().mapIndexed { index, userId ->
            val existing = currentQueue[userId] ?: RotationItem(userId = userId, position = index + 1)
            existing.copy(position = index + 1, updatedAt = System.currentTimeMillis())
        }
        persistRotationQueue(updatedItems)

        rotationDao.insertAdjustment(
            RotationAdjustment(
                affectedUserId = userIdListInOrder.firstOrNull() ?: 0,
                previousPosition = 1,
                newPosition = 1,
                adjustmentType = "reorder",
                reason = reason.ifBlank { "Ordre de rotation mis à jour" },
                changedBy = changedBy.ifBlank { "Admin" }
            )
        )
    }

    suspend fun adjustRotationTurn(
        userId: Long,
        adjustmentType: String, // skip, postpone, exchange, reassign, reset
        reason: String,
        targetUserId: Long? = null,
        changedBy: String = "Admin"
    ) = database.withTransaction {
        val queue = rotationDao.getRotationQueueList().sortedBy { it.position }.toMutableList()
        val selectedIndex = queue.indexOfFirst { it.userId == userId }
        if (selectedIndex == -1) return@withTransaction

        val previousPosition = queue[selectedIndex].position

        when (adjustmentType) {
            "skip" -> queue.add(queue.removeAt(selectedIndex))

            "postpone" -> {
                if (selectedIndex < queue.lastIndex) {
                    val item = queue.removeAt(selectedIndex)
                    queue.add(selectedIndex + 1, item)
                }
            }

            "exchange" -> {
                val otherIndex = targetUserId?.let { target ->
                    queue.indexOfFirst { it.userId == target }
                } ?: -1
                if (otherIndex >= 0 && otherIndex != selectedIndex) {
                    val selected = queue[selectedIndex]
                    queue[selectedIndex] = queue[otherIndex]
                    queue[otherIndex] = selected
                }
            }

            "reassign" -> {
                val otherIndex = targetUserId?.let { target ->
                    queue.indexOfFirst { it.userId == target }
                } ?: -1
                if (otherIndex >= 0 && otherIndex != selectedIndex) {
                    val replacement = queue.removeAt(otherIndex)
                    val destination = if (otherIndex < selectedIndex) selectedIndex - 1 else selectedIndex
                    queue.add(destination, replacement)
                }
            }

            "reset" -> queue.sortBy { it.userId }
        }

        persistRotationQueue(queue)
        val newPosition = rotationDao.getRotationForUser(userId)?.position ?: previousPosition

        rotationDao.insertAdjustment(
            RotationAdjustment(
                affectedUserId = userId,
                previousPosition = previousPosition,
                newPosition = newPosition,
                adjustmentType = adjustmentType,
                reason = reason.ifBlank { "Ajustement manuel de la rotation" },
                changedBy = changedBy.ifBlank { "Admin" }
            )
        )
    }

    // Events
    val allEvents: Flow<List<Event>> = eventDao.getAllEvents()
    val completedEvents: Flow<List<Event>> = eventDao.getCompletedEvents()
    val upcomingEvents: Flow<List<Event>> = eventDao.getUpcomingEvents()

    fun getNextUpcomingEvent(): Flow<Event?> {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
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
    ): Long = database.withTransaction {
        val eventId = eventDao.insertEvent(event.copy(updatedAt = System.currentTimeMillis()))

        eventDao.deleteEventDishes(eventId)
        val dishMappings = selectedDishIds.distinct().map { dishId ->
            EventDish(eventId = eventId, dishId = dishId, dishType = "main")
        }
        if (dishMappings.isNotEmpty()) eventDao.insertEventDishes(dishMappings)

        customDishNames
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinct()
            .forEach { customDish ->
                val customId = dishDao.insertDish(
                    Dish(
                        nameFr = customDish,
                        category = "main",
                        description = "Grand plat ajouté pour ${event.title}",
                        servingSize = "8-10 personnes"
                    )
                )
                eventDao.insertEventDish(
                    EventDish(eventId = eventId, dishId = customId, dishType = "main")
                )
            }

        eventId
    }

    /** Updates event metadata without touching its menu. */
    suspend fun updateEventDetails(event: Event) {
        eventDao.updateEvent(event.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateEventStatus(eventId: Long, newStatus: String) = database.withTransaction {
        val event = eventDao.getEventById(eventId) ?: return@withTransaction
        if (event.status == newStatus) return@withTransaction

        eventDao.updateEvent(event.copy(status = newStatus, updatedAt = System.currentTimeMillis()))

        // Completing an event advances the host once. Repeated taps are idempotent.
        if (newStatus == "completed") {
            val queue = rotationDao.getRotationQueueList().sortedBy { it.position }.toMutableList()
            val hostIndex = queue.indexOfFirst { it.userId == event.hostUserId }
            if (hostIndex >= 0) {
                val originalHost = queue.removeAt(hostIndex)
                val completedHost = originalHost.copy(
                    lastHostedAt = System.currentTimeMillis(),
                    hostedCount = originalHost.hostedCount + 1,
                    updatedAt = System.currentTimeMillis()
                )
                queue.add(completedHost)
                persistRotationQueue(queue)

                rotationDao.insertAdjustment(
                    RotationAdjustment(
                        affectedUserId = event.hostUserId,
                        previousPosition = hostIndex + 1,
                        newPosition = queue.size,
                        adjustmentType = "completed",
                        reason = "Repas terminé : ${event.title}",
                        changedBy = "Système"
                    )
                )
            }
        }
    }

    suspend fun duplicateEvent(eventId: Long): Long = database.withTransaction {
        val original = eventDao.getEventById(eventId) ?: return@withTransaction 0L
        val originalDishes = eventDao.getEventDishesList(eventId)

        val copy = original.copy(
            id = 0,
            title = "Copie de ${original.title}",
            slug = "ev-copy-${System.currentTimeMillis()}",
            status = "draft",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val newId = eventDao.insertEvent(copy)
        val newDishes = originalDishes.map { it.copy(id = 0, eventId = newId) }
        if (newDishes.isNotEmpty()) eventDao.insertEventDishes(newDishes)
        newId
    }

    suspend fun deleteEvent(event: Event) = database.withTransaction {
        attendanceDao.deleteAttendanceForEvent(event.id)
        eventDao.deleteEventDishes(event.id)
        eventDao.deleteEvent(event)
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

    fun getAttendanceForEvent(eventId: Long): Flow<List<Attendance>> =
        attendanceDao.getAttendanceForEvent(eventId)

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
            additionalGuests = additionalGuests.coerceAtLeast(0),
            dietaryNote = dietaryNote.trim(),
            message = message.trim(),
            respondedAt = System.currentTimeMillis()
        ) ?: Attendance(
            eventId = eventId,
            userId = userId,
            response = response,
            additionalGuests = additionalGuests.coerceAtLeast(0),
            dietaryNote = dietaryNote.trim(),
            message = message.trim(),
            respondedAt = System.currentTimeMillis()
        )
        attendanceDao.insertOrUpdateAttendance(attendance)
    }

    // Event photos
    fun getEventPhotos(eventId: Long): Flow<List<EventPhoto>> = eventDao.getEventPhotos(eventId)
    suspend fun addEventPhoto(photo: EventPhoto) = eventDao.insertEventPhoto(photo)
}
