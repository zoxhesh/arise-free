package com.arisefree.data.seed

import android.content.Context
import com.arisefree.data.model.*
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.data.repository.ProgramRepository
import com.arisefree.data.repository.WorkoutRepository
import com.arisefree.data.repository.ProfileRepository
import com.arisefree.data.repository.TrackingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSeeder @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val programRepository: ProgramRepository,
    private val workoutRepository: WorkoutRepository,
    private val profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository
) {

    fun seedIfNeeded() {
        CoroutineScope(Dispatchers.IO).launch {
            val exerciseCount = exerciseRepository.getBuiltInCount()
                .firstOrNull() ?: 0

            if (exerciseCount == 0) {
                seedDatabase()
            }
        }
    }

    private suspend fun seedDatabase() {
        // Insert exercises
        val exercises = SeedData.generateExercises()
        exerciseRepository.insertAll(exercises)

        // Insert programs
        val programs = SeedData.generatePrograms()
        programRepository.insertAll(programs)

        // Insert workouts
        val workouts = SeedData.generateWorkouts()
        workoutRepository.insertAll(workouts)

        // Insert achievements
        val achievements = SeedData.generateAchievements()
        profileRepository.insertAchievements(achievements)

        // Create default profile if none exists
        val profile = profileRepository.getProfile("default").firstOrNull()
        if (profile == null) {
            // Profile will be created during onboarding
        }
    }

    fun forceReseed() {
        CoroutineScope(Dispatchers.IO).launch {
            // Clear custom data
            exerciseRepository.deleteAllCustom()
            workoutRepository.deleteAllCustom()
            programRepository.deleteAllCustom()

            // Re-seed built-in data
            seedDatabase()
        }
    }
}