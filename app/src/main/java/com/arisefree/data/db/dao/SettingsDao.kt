package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.arisefree.data.model.Setting
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: Setting): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(settings: List<Setting>)

    @Update
    suspend fun update(setting: Setting): Int

    @Query("SELECT * FROM settings WHERE key = :key")
    fun getByKey(key: String): Flow<Setting?>

    @Query("SELECT * FROM settings")
    fun getAll(): Flow<List<Setting>>

    @Query("DELETE FROM settings WHERE key = :key")
    suspend fun delete(key: String): Int

    @Query("DELETE FROM settings")
    suspend fun clearAll(): Int
}