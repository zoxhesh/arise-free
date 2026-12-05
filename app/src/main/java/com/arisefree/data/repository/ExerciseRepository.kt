package com.arisefree.data.repository

import com.arisefree.data.db.dao.ExerciseDao
import com.arisefree.data.model.Exercise
import com.arisefree.data.model.MuscleGroup
import com.arisefree.data.model.Equipment
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.ExerciseType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepository @Inject constructor(
    private val exerciseDao: ExerciseDao
) {

    fun getAll(): Flow<List<Exercise>> = exerciseDao.getAll()

    fun getAllBuiltIn(): Flow<List<Exercise>> = exerciseDao.getAllBuiltIn()

    fun getAllCustom(): Flow<List<Exercise>> = exerciseDao.getAllCustom()

    fun getById(id: String): Flow<Exercise?> = exerciseDao.getById(id)

    fun getByIds(ids: List<String>): Flow<List<Exercise>> = exerciseDao.getByIds(ids)

    fun getByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>> =
        exerciseDao.getByMuscleGroup(muscleGroup.name)

    fun getByEquipment(equipment: Equipment): Flow<List<Exercise>> =
        exerciseDao.getByEquipment(equipment.name)

    fun getByDifficulty(difficulty: Difficulty): Flow<List<Exercise>> =
        exerciseDao.getByDifficulty(difficulty.name)

    fun getByType(type: ExerciseType): Flow<List<Exercise>> =
        exerciseDao.getByType(type.name)

    fun search(query: String): Flow<List<Exercise>> = exerciseDao.search(query)

    fun getMuscleGroups(): Flow<List<String>> = exerciseDao.getMuscleGroups()

    suspend fun insert(exercise: Exercise) = exerciseDao.insert(exercise)

    suspend fun insertAll(exercises: List<Exercise>) = exerciseDao.insertAll(exercises)

    suspend fun update(exercise: Exercise) = exerciseDao.update(exercise)

    suspend fun delete(id: String) = exerciseDao.delete(id)

    suspend fun deleteAllCustom() = exerciseDao.deleteAllCustom()
}