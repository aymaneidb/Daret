package com.example.data.dao

import androidx.room.*
import com.example.data.model.Attendance
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE eventId = :eventId")
    fun getAttendanceForEvent(eventId: Long): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE eventId = :eventId")
    suspend fun getAttendanceListForEvent(eventId: Long): List<Attendance>

    @Query("SELECT * FROM attendance WHERE eventId = :eventId AND userId = :userId LIMIT 1")
    suspend fun getUserAttendance(eventId: Long, userId: Long): Attendance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAttendance(attendance: Attendance): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendances(attendances: List<Attendance>)

    @Query("DELETE FROM attendance WHERE eventId = :eventId")
    suspend fun deleteAttendanceForEvent(eventId: Long)
}
