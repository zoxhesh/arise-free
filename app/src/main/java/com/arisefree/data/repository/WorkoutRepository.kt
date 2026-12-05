package com.arisefree.data.repository

import com.arisefree.data.db.dao.WorkoutDao
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutType
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.MuscleGroup
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val workoutDao: WorkoutDao
) {

    fun getAll(): Flow<List<Workout>> = workoutDao.getAll()

    fun getAllBuiltIn(): Flow<List<Workout>> = workoutDao.getAllBuiltIn()

    fun getAllCustom(): Flow<List<Workout>> = workoutDao.getAllCustom()

    fun getStandaloneWorkouts(): Flow<List<Workout>> = workoutDao.getStandaloneWorkouts()

    fun getById(id: String): Flow<Workout?> = workoutDao.getById(id)

    fun getByIds(ids: List<String>): Flow<List<Workout>> = workoutDao.getByIds(ids)

    fun getByProgramId(programId: String): Flow<List<Workout>> = workoutDao.getByProgramId(programId)

    fun getByType(type: WorkoutType): Flow<List<Workout>> = workoutDao.getByType(type.name)

    fun getByDifficulty(difficulty: Difficulty): Flow<List<Workout>> = workoutDao.getByDifficulty(difficulty.name)

    fun getByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Workout>> = workoutDao.getByMuscleGroup(muscleGroup.name)

    fun search(query: String): Flow<List<Workout>> = workoutDao.search(query)

    suspend fun insert(workout: Workout) = workoutDao.insert(workout)

    suspend fun insertAll(workouts: List<Workout>) = workoutDao.insertAll(workouts)

    suspend fun update(workout: Workout) = workoutDao.update(workout)

    suspend fun delete(id: String) = workoutDao.delete(id)

    suspend fun deleteAllCustom() = workoutDao.deleteAllCustom()
}