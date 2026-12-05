package com.arisefree.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.arisefree.data.model.BodyMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(measurements: List<BodyMeasurement>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: BodyMeasurement): Long

    @Update
    suspend fun update(measurement: BodyMeasurement): Int

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("SELECT * FROM body_measurements WHERE id = :id")
    fun getById(id: String): Flow<BodyMeasurement?>

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY date DESC")
    fun getAllByUser(userId: String): Flow<List<BodyMeasurement>>

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY date DESC LIMIT 1")
    fun getLatest(userId: String): Flow<BodyMeasurement?>

    @Query("SELECT * FROM body_measurements WHERE userId = :userId AND date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getByDateRange(userId: String, startDate: Long, endDate: Long): Flow<List<BodyMeasurement>>

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY date ASC")
    fun getAllOrderedAsc(userId: String): Flow<List<BodyMeasurement>>

    @Query("SELECT weight FROM body_measurements WHERE userId = :userId ORDER BY date ASC")
    fun getWeightHistory(userId: String): Flow<List<Double>>

    @Query("SELECT bodyFatPercentage FROM body_measurements WHERE userId = :userId ORDER BY date ASC")
    fun getBodyFatHistory(userId: String): Flow<List<Double>>

    @Query("SELECT measurements FROM body_measurements WHERE userId = :userId ORDER BY date ASC")
    fun getMeasurementsHistory(userId: String): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM body_measurements WHERE userId = :userId")
    fun getCount(userId: String): Flow<Int>
}