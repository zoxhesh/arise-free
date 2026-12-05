package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.arisefree.data.model.Program
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(programs: List<Program>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(program: Program): Long

    @Update
    suspend fun update(program: Program): Int

    @Query("DELETE FROM programs WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("DELETE FROM programs WHERE isCustom = 1")
    suspend fun deleteAllCustom(): Int

    @Query("SELECT * FROM programs WHERE id = :id")
    fun getById(id: String): Flow<Program?>

    @Query("SELECT * FROM programs WHERE isCustom = 0 ORDER BY name ASC")
    fun getAllBuiltIn(): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE isCustom = 1 ORDER BY createdAt DESC")
    fun getAllCustom(): Flow<List<Program>>

    @Query("SELECT * FROM programs ORDER BY name ASC")
    fun getAll(): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE difficulty = :difficulty ORDER BY name ASC")
    fun getByDifficulty(difficulty: String): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun search(query: String): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE :goal IN (targetGoals) ORDER BY name ASC")
    fun getByGoal(goal: String): Flow<List<Program>>

    @Query("SELECT DISTINCT category FROM programs ORDER BY category ASC")
    fun getCategories(): Flow<List<String>>

    @Transaction
    @Query("SELECT * FROM programs WHERE id IN (:ids)")
    fun getByIds(ids: List<String>): Flow<List<Program>>
}