package com.arisefree.data.repository

import com.arisefree.data.db.dao.SessionDao
import com.arisefree.data.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao
) {

    fun getAllByUser(userId: String): Flow<List<WorkoutSession>> = sessionDao.getAllByUser(userId)

    fun getCompletedByUser(userId: String): Flow<List<WorkoutSession>> = sessionDao.getCompletedByUser(userId)

    fun getByWorkoutId(userId: String, workoutId: String): Flow<List<WorkoutSession>> = sessionDao.getByWorkoutId(userId, workoutId)

    fun getByDate(userId: String, date: Long): Flow<List<WorkoutSession>> = sessionDao.getByDate(userId, date)

    fun getByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<WorkoutSession>> = sessionDao.getByDateRange(userId, startTime, endTime)

    fun getActiveSession(userId: String): Flow<WorkoutSession?> = sessionDao.getActiveSession(userId)

    fun getById(id: String): Flow<WorkoutSession?> = sessionDao.getById(id)

    fun getByIds(ids: List<String>): Flow<List<WorkoutSession>> = sessionDao.getByIds(ids)

    fun getCompletedCount(userId: String): Flow<Int> = sessionDao.getCompletedCount(userId)

    fun getTotalDuration(userId: String): Flow<Int?> = sessionDao.getTotalDuration(userId)

    fun getTotalCalories(userId: String): Flow<Int?> = sessionDao.getTotalCalories(userId)

    fun getLastWorkoutTime(userId: String): Flow<Long?> = sessionDao.getLastWorkoutTime(userId)

    suspend fun insert(session: WorkoutSession) = sessionDao.insert(session)

    suspend fun insertAll(sessions: List<WorkoutSession>) = sessionDao.insertAll(sessions)

    suspend fun update(session: WorkoutSession) = sessionDao.update(session)

    suspend fun delete(id: String) = sessionDao.delete(id)
}