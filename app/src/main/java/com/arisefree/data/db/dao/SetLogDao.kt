package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.arisefree.data.model.SetLog
import kotlinx.coroutines.flow.Flow

@Dao
interface SetLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SetLog>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SetLog): Long

    @Update
    suspend fun update(log: SetLog): Int

    @Query("DELETE FROM set_logs WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("DELETE FROM set_logs WHERE sessionId = :sessionId")
    suspend fun deleteBySessionId(sessionId: String): Int

    @Query("SELECT * FROM set_logs WHERE id = :id")
    fun getById(id: Long): Flow<SetLog?>

    @Query("SELECT * FROM set_logs WHERE sessionId = :sessionId ORDER BY exerciseId, setNumber")
    fun getBySessionId(sessionId: String): Flow<List<SetLog>>

    @Query("SELECT * FROM set_logs WHERE sessionId = :sessionId AND exerciseId = :exerciseId ORDER BY setNumber")
    fun getBySessionAndExercise(sessionId: String, exerciseId: String): Flow<List<SetLog>>

    @Query("SELECT * FROM set_logs WHERE userId = :userId AND exerciseId = :exerciseId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentByExercise(userId: String, exerciseId: String, limit: Int): Flow<List<SetLog>>

    @Query("SELECT MAX(weight) FROM set_logs WHERE sessionId IN (SELECT id FROM workout_sessions WHERE userId = :userId) AND exerciseId = :exerciseId AND isCompleted = 1")
    fun getMaxWeight(userId: String, exerciseId: String): Flow<Double?>

    @Query("SELECT MAX(weight * reps) FROM set_logs WHERE sessionId IN (SELECT id FROM workout_sessions WHERE userId = :userId) AND exerciseId = :exerciseId AND isCompleted = 1")
    fun getMaxVolume(userId: String, exerciseId: String): Flow<Double?>

    @Query("SELECT MAX(reps) FROM set_logs WHERE sessionId IN (SELECT id FROM workout_sessions WHERE userId = :userId) AND exerciseId = :exerciseId AND isCompleted = 1")
    fun getMaxReps(userId: String, exerciseId: String): Flow<Int?>

    @Query("SELECT * FROM set_logs WHERE sessionId IN (SELECT id FROM workout_sessions WHERE userId = :userId) AND exerciseId = :exerciseId AND isCompleted = 1 ORDER BY timestamp DESC LIMIT 1")
    fun getLastSet(userId: String, exerciseId: String): Flow<SetLog?>

    @Query("SELECT COUNT(DISTINCT sessionId) FROM set_logs WHERE sessionId IN (SELECT id FROM workout_sessions WHERE userId = :userId) AND exerciseId = :exerciseId")
    fun getExerciseFrequency(userId: String, exerciseId: String): Flow<Int>
}