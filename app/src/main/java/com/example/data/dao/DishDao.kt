package com.example.data.dao

import androidx.room.*
import com.example.data.model.Dish
import kotlinx.coroutines.flow.Flow

@Dao
interface DishDao {
    @Query("SELECT * FROM dishes WHERE active = 1 ORDER BY timesServed DESC, nameFr ASC")
    fun getAllDishes(): Flow<List<Dish>>

    @Query("SELECT * FROM dishes WHERE category = :category AND active = 1 ORDER BY nameFr ASC")
    fun getDishesByCategory(category: String): Flow<List<Dish>>

    @Query("SELECT * FROM dishes WHERE id = :dishId LIMIT 1")
    suspend fun getDishById(dishId: Long): Dish?

    @Query("SELECT * FROM dishes WHERE id IN (:dishIds)")
    suspend fun getDishesByIds(dishIds: List<Long>): List<Dish>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDish(dish: Dish): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDishes(dishes: List<Dish>): List<Long>

    @Update
    suspend fun updateDish(dish: Dish)

    @Delete
    suspend fun deleteDish(dish: Dish)
}
