package com.arisefree.data.repository

import com.arisefree.data.db.dao.ProgramDao
import com.arisefree.data.model.Program
import com.arisefree.data.model.ProgramCategory
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.FitnessGoal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgramRepository @Inject constructor(
    private val programDao: ProgramDao
) {

    fun getAll(): Flow<List<Program>> = programDao.getAll()

    fun getAllBuiltIn(): Flow<List<Program>> = programDao.getAllBuiltIn()

    fun getAllCustom(): Flow<List<Program>> = programDao.getAllCustom()

    fun getById(id: String): Flow<Program?> = programDao.getById(id)

    fun getByIds(ids: List<String>): Flow<List<Program>> = programDao.getByIds(ids)

    fun getByCategory(category: ProgramCategory): Flow<List<Program>> = programDao.getByCategory(category.name)

    fun getByDifficulty(difficulty: Difficulty): Flow<List<Program>> = programDao.getByDifficulty(difficulty.name)

    fun getByGoal(goal: FitnessGoal): Flow<List<Program>> = programDao.getByGoal(goal.name)

    fun search(query: String): Flow<List<Program>> = programDao.search(query)

    fun getCategories(): Flow<List<String>> = programDao.getCategories()

    suspend fun insert(program: Program) = programDao.insert(program)

    suspend fun insertAll(programs: List<Program>) = programDao.insertAll(programs)

    suspend fun update(program: Program) = programDao.update(program)

    suspend fun delete(id: String) = programDao.delete(id)

    suspend fun deleteAllCustom() = programDao.deleteAllCustom()
}