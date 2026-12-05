package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.arisefree.data.model.Workout
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workouts: List<Workout>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: Workout): Long

    @Update
    suspend fun update(workout: Workout): Int

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("DELETE FROM workouts WHERE isCustom = 1")
    suspend fun deleteAllCustom(): Int

    @Query("SELECT * FROM workouts WHERE id = :id")
    fun getById(id: String): Flow<Workout?>

    @Query("SELECT * FROM workouts WHERE programId = :programId ORDER BY weekNumber, dayNumber")
    fun getByProgramId(programId: String): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE isCustom = 0 ORDER BY name ASC")
    fun getAllBuiltIn(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE isCustom = 1 ORDER BY createdAt DESC")
    fun getAllCustom(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts ORDER BY name ASC")
    fun getAll(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE workoutType = :type ORDER BY name ASC")
    fun getByType(type: String): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE difficulty = :difficulty ORDER BY name ASC")
    fun getByDifficulty(difficulty: String): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun search(query: String): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE :muscleGroup IN (targetMuscleGroups) ORDER BY name ASC")
    fun getByMuscleGroup(muscleGroup: String): Flow<List<Workout>>

    @Query("SELECT COUNT(*) FROM workouts WHERE isCustom = 0")
    fun getBuiltInCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM workouts WHERE isCustom = 1")
    fun getCustomCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id IN (:ids)")
    fun getByIds(ids: List<String>): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE programId IS NULL AND isCustom = 0 ORDER BY name ASC")
    fun getStandaloneWorkouts(): Flow<List<Workout>>
}