package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.arisefree.data.model.Exercise
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<Exercise>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: Exercise): Long

    @Update
    suspend fun update(exercise: Exercise): Int

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("DELETE FROM exercises WHERE isCustom = 1")
    suspend fun deleteAllCustom(): Int

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getById(id: String): Flow<Exercise?>

    @Query("SELECT * FROM exercises WHERE isCustom = 0 ORDER BY name ASC")
    fun getAllBuiltIn(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE isCustom = 1 ORDER BY createdAt DESC")
    fun getAllCustom(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun getAll(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE muscleGroup = :muscleGroup ORDER BY name ASC")
    fun getByMuscleGroup(muscleGroup: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE equipment = :equipment ORDER BY name ASC")
    fun getByEquipment(equipment: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE difficulty = :difficulty ORDER BY name ASC")
    fun getByDifficulty(difficulty: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE exerciseType = :type ORDER BY name ASC")
    fun getByType(type: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun search(query: String): Flow<List<Exercise>>

    @Query("SELECT DISTINCT muscleGroup FROM exercises ORDER BY muscleGroup ASC")
    fun getMuscleGroups(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM exercises WHERE isCustom = 0")
    fun getBuiltInCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM exercises WHERE isCustom = 1")
    fun getCustomCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM exercises WHERE id IN (:ids)")
    fun getByIds(ids: List<String>): Flow<List<Exercise>>
}