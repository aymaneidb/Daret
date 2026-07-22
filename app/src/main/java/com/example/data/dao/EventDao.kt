package com.example.data.dao

import androidx.room.*
import com.example.data.model.Event
import com.example.data.model.EventDish
import com.example.data.model.EventPhoto
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY date DESC, startTime DESC")
    fun getAllEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE status = 'confirmed' AND date >= :currentDate ORDER BY date ASC LIMIT 1")
    fun getNextUpcomingEvent(currentDate: String): Flow<Event?>

    @Query("SELECT * FROM events WHERE status = 'completed' ORDER BY date DESC")
    fun getCompletedEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE status IN ('confirmed', 'draft') ORDER BY date ASC")
    fun getUpcomingEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    suspend fun getEventById(eventId: Long): Event?

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    fun getEventByIdFlow(eventId: Long): Flow<Event?>

    @Query("SELECT * FROM events WHERE slug = :slug LIMIT 1")
    suspend fun getEventBySlug(slug: String): Event?

    @Query("SELECT * FROM events WHERE slug = :slug LIMIT 1")
    fun getEventBySlugFlow(slug: String): Flow<Event?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<Event>): List<Long>

    @Update
    suspend fun updateEvent(event: Event)

    @Delete
    suspend fun deleteEvent(event: Event)

    // Event Dishes mapping
    @Query("SELECT * FROM event_dishes WHERE eventId = :eventId")
    fun getEventDishes(eventId: Long): Flow<List<EventDish>>

    @Query("SELECT * FROM event_dishes WHERE eventId = :eventId")
    suspend fun getEventDishesList(eventId: Long): List<EventDish>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventDish(eventDish: EventDish): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventDishes(eventDishes: List<EventDish>)

    @Query("DELETE FROM event_dishes WHERE eventId = :eventId")
    suspend fun deleteEventDishes(eventId: Long)

    // Photos
    @Query("SELECT * FROM event_photos WHERE eventId = :eventId ORDER BY createdAt DESC")
    fun getEventPhotos(eventId: Long): Flow<List<EventPhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventPhoto(photo: EventPhoto): Long
}
