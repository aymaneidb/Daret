package com.example.data.dao

import androidx.room.*
import com.example.data.model.DishVote
import kotlinx.coroutines.flow.Flow

@Dao
interface DishVoteDao {
    @Query("SELECT * FROM dish_votes WHERE eventId = :eventId")
    fun getVotesForEvent(eventId: Long): Flow<List<DishVote>>

    @Query("SELECT * FROM dish_votes")
    fun getAllVotes(): Flow<List<DishVote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVote(vote: DishVote): Long

    @Query("DELETE FROM dish_votes WHERE eventId = :eventId AND dishId = :dishId AND userId = :userId")
    suspend fun deleteVote(eventId: Long, dishId: Long, userId: Long)

    @Query("SELECT * FROM dish_votes WHERE eventId = :eventId AND dishId = :dishId AND userId = :userId LIMIT 1")
    suspend fun getVote(eventId: Long, dishId: Long, userId: Long): DishVote?
}
