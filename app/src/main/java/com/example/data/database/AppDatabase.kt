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
    version = 5,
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
        private const val DATABASE_NAME = "daret_database"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    // Daret is still an MVP. A clean rebuild is safer than a startup
                    // crash when a development build changes the local Room schema.
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun resetDatabase(context: Context) {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
                context.applicationContext.deleteDatabase(DATABASE_NAME)
            }
        }
    }
}
