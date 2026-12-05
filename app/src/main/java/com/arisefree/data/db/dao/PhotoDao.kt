package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.arisefree.data.model.ProgressPhoto
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(photos: List<ProgressPhoto>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: ProgressPhoto): Long

    @Update
    suspend fun update(photo: ProgressPhoto): Int

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("SELECT * FROM progress_photos WHERE id = :id")
    fun getById(id: String): Flow<ProgressPhoto?>

    @Query("SELECT * FROM progress_photos WHERE userId = :userId ORDER BY date DESC")
    fun getAllByUser(userId: String): Flow<List<ProgressPhoto>>

    @Query("SELECT * FROM progress_photos WHERE userId = :userId AND :tag IN (tags) ORDER BY date DESC")
    fun getByTag(userId: String, tag: String): Flow<List<ProgressPhoto>>

    @Query("SELECT * FROM progress_photos WHERE userId = :userId AND date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getByDateRange(userId: String, startDate: Long, endDate: Long): Flow<List<ProgressPhoto>>

    @Query("SELECT COUNT(*) FROM progress_photos WHERE userId = :userId")
    fun getCount(userId: String): Flow<Int>
}