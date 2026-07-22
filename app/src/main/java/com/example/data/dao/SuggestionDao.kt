package com.example.data.dao

import androidx.room.*
import com.example.data.model.Suggestion
import kotlinx.coroutines.flow.Flow

@Dao
interface SuggestionDao {
    @Query("SELECT * FROM suggestions ORDER BY createdAt DESC")
    fun getAllSuggestions(): Flow<List<Suggestion>>

    @Query("SELECT * FROM suggestions WHERE userId = :userId ORDER BY createdAt DESC")
    fun getSuggestionsForUser(userId: Long): Flow<List<Suggestion>>

    @Query("SELECT COUNT(*) FROM suggestions WHERE userId = :userId AND type = 'dish_suggestion'")
    suspend fun countDishSuggestionsByUser(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuggestion(suggestion: Suggestion): Long

    @Update
    suspend fun updateSuggestion(suggestion: Suggestion)

    @Delete
    suspend fun deleteSuggestion(suggestion: Suggestion)
}
