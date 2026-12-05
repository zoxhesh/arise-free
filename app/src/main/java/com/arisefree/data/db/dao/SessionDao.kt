package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.arisefree.data.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<WorkoutSession>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: WorkoutSession): Long

    @Update
    suspend fun update(session: WorkoutSession): Int

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    fun getById(id: String): Flow<WorkoutSession?>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId ORDER BY startTime DESC")
    fun getAllByUser(userId: String): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId AND isCompleted = 1 ORDER BY startTime DESC")
    fun getCompletedByUser(userId: String): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId AND workoutId = :workoutId ORDER BY startTime DESC")
    fun getByWorkoutId(userId: String, workoutId: String): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId AND date(startTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY startTime DESC")
    fun getByDate(userId: String, date: Long): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId AND startTime >= :startTime AND startTime <= :endTime ORDER BY startTime DESC")
    fun getByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId AND isCompleted = 0 ORDER BY startTime DESC LIMIT 1")
    fun getActiveSession(userId: String): Flow<WorkoutSession?>

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE userId = :userId AND isCompleted = 1")
    fun getCompletedCount(userId: String): Flow<Int>

    @Query("SELECT SUM(durationSeconds) FROM workout_sessions WHERE userId = :userId AND isCompleted = 1")
    fun getTotalDuration(userId: String): Flow<Int?>

    @Query("SELECT SUM(caloriesBurned) FROM workout_sessions WHERE userId = :userId AND isCompleted = 1")
    fun getTotalCalories(userId: String): Flow<Int?>

    @Query("SELECT MAX(startTime) FROM workout_sessions WHERE userId = :userId AND isCompleted = 1")
    fun getLastWorkoutTime(userId: String): Flow<Long?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id IN (:ids)")
    fun getByIds(ids: List<String>): Flow<List<WorkoutSession>>
}