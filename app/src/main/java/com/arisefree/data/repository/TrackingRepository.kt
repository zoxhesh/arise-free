package com.arisefree.data.repository

import com.arisefree.data.db.dao.SetLogDao
import com.arisefree.data.db.dao.MeasurementDao
import com.arisefree.data.db.dao.PhotoDao
import com.arisefree.data.model.SetLog
import com.arisefree.data.model.BodyMeasurement
import com.arisefree.data.model.ProgressPhoto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackingRepository @Inject constructor(
    private val setLogDao: SetLogDao,
    private val measurementDao: MeasurementDao,
    private val photoDao: PhotoDao
) {

    // Set Logs
    fun getBySessionId(sessionId: String): Flow<List<SetLog>> = setLogDao.getBySessionId(sessionId)

    fun getBySessionAndExercise(sessionId: String, exerciseId: String): Flow<List<SetLog>> =
        setLogDao.getBySessionAndExercise(sessionId, exerciseId)

    fun getRecentByExercise(userId: String, exerciseId: String, limit: Int): Flow<List<SetLog>> =
        setLogDao.getRecentByExercise(userId, exerciseId, limit)

    fun getMaxWeight(userId: String, exerciseId: String): Flow<Double?> = setLogDao.getMaxWeight(userId, exerciseId)

    fun getMaxVolume(userId: String, exerciseId: String): Flow<Double?> = setLogDao.getMaxVolume(userId, exerciseId)

    fun getMaxReps(userId: String, exerciseId: String): Flow<Int?> = setLogDao.getMaxReps(userId, exerciseId)

    fun getLastSet(userId: String, exerciseId: String): Flow<SetLog?> = setLogDao.getLastSet(userId, exerciseId)

    fun getExerciseFrequency(userId: String, exerciseId: String): Flow<Int> = setLogDao.getExerciseFrequency(userId, exerciseId)

    suspend fun insertSetLog(log: SetLog) = setLogDao.insert(log)

    suspend fun insertSetLogs(logs: List<SetLog>) = setLogDao.insertAll(logs)

    suspend fun updateSetLog(log: SetLog) = setLogDao.update(log)

    suspend fun deleteSetLog(id: Long) = setLogDao.delete(id)

    suspend fun deleteBySessionId(sessionId: String) = setLogDao.deleteBySessionId(sessionId)

    // Body Measurements
    fun getAllMeasurements(userId: String): Flow<List<BodyMeasurement>> = measurementDao.getAllByUser(userId)

    fun getLatestMeasurement(userId: String): Flow<BodyMeasurement?> = measurementDao.getLatest(userId)

    fun getMeasurementsByDateRange(userId: String, startDate: Long, endDate: Long): Flow<List<BodyMeasurement>> =
        measurementDao.getByDateRange(userId, startDate, endDate)

    fun getAllMeasurementsAsc(userId: String): Flow<List<BodyMeasurement>> = measurementDao.getAllOrderedAsc(userId)

    fun getWeightHistory(userId: String): Flow<List<Double>> = measurementDao.getWeightHistory(userId)

    fun getBodyFatHistory(userId: String): Flow<List<Double>> = measurementDao.getBodyFatHistory(userId)

    fun getMeasurementsHistory(userId: String): Flow<List<String>> = measurementDao.getMeasurementsHistory(userId)

    fun getMeasurementCount(userId: String): Flow<Int> = measurementDao.getCount(userId)

    suspend fun insertMeasurement(measurement: BodyMeasurement) = measurementDao.insert(measurement)

    suspend fun insertMeasurements(measurements: List<BodyMeasurement>) = measurementDao.insertAll(measurements)

    suspend fun updateMeasurement(measurement: BodyMeasurement) = measurementDao.update(measurement)

    suspend fun deleteMeasurement(id: String) = measurementDao.delete(id)

    // Progress Photos
    fun getAllPhotos(userId: String): Flow<List<ProgressPhoto>> = photoDao.getAllByUser(userId)

    fun getPhotosByTag(userId: String, tag: String): Flow<List<ProgressPhoto>> = photoDao.getByTag(userId, tag)

    fun getPhotosByDateRange(userId: String, startDate: Long, endDate: Long): Flow<List<ProgressPhoto>> =
        photoDao.getByDateRange(userId, startDate, endDate)

    fun getPhotoCount(userId: String): Flow<Int> = photoDao.getCount(userId)

    suspend fun insertPhoto(photo: ProgressPhoto) = photoDao.insert(photo)

    suspend fun insertPhotos(photos: List<ProgressPhoto>) = photoDao.insertAll(photos)

    suspend fun updatePhoto(photo: ProgressPhoto) = photoDao.update(photo)

    suspend fun deletePhoto(id: String) = photoDao.delete(id)
}