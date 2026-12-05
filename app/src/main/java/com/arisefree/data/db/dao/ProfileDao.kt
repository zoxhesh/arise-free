package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.arisefree.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfile): Long

    @Update
    suspend fun update(profile: UserProfile): Int

    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    fun getById(userId: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE userId = 'default'")
    fun getDefault(): Flow<UserProfile?>

    @Query("DELETE FROM user_profiles WHERE userId = :userId")
    suspend fun delete(userId: String): Int

    @Query("SELECT COUNT(*) FROM user_profiles")
    fun getCount(): Flow<Int>
}