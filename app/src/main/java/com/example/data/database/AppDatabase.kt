package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.*
import com.example.data.model.*

@Database(
    entities = [
        User::class,
        RotationItem::class,
        RotationAdjustment::class,
        Event::class,
        Dish::class,
        EventDish::class,
        Attendance::class,
        EventPhoto::class,
        Suggestion::class,
        DishVote::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun rotationDao(): RotationDao
    abstract fun eventDao(): EventDao
    abstract fun dishDao(): DishDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun suggestionDao(): SuggestionDao
    abstract fun dishVoteDao(): DishVoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dourna_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
