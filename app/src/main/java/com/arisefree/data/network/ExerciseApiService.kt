package com.arisefree.data.network

import com.arisefree.data.model.Exercise
import io.ktor.client.HttpClient
import io.ktor.client.call.get
import io.ktor.client.request.url
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString

@Serializable
data class WgerExercise(
    val id: Int,
    val name: String,
    val description: String,
    val category: Int,
    val muscles: List<Int>,
    val muscles_secondary: List<Int>,
    val equipment: List<Int>,
    val language: Int
)

@Serializable
data class WgerResponse<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

class ExerciseApiService(private val client: HttpClient) {

    private val baseUrl = "https://wger.de/api/v2"

    suspend fun fetchExercises(): Result<List<Exercise>> {
        return try {
            val response = client.get<String> {
                url("$baseUrl/exerciseinfo/?language=2&limit=500")
            }
            val wgerResponse = kotlinx.serialization.json.Json.decodeFromString<WgerResponse<WgerExercise>>(response)
            val exercises = wgerResponse.results.map { mapWgerExercise(it) }
            Result.success(exercises)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapWgerExercise(wger: WgerExercise): Exercise {
        // Map wger categories to our MuscleGroup
        val muscleGroup = when (wger.category) {
            1 -> MuscleGroup.CHEST
            2 -> MuscleGroup.BACK
            3 -> MuscleGroup.SHOULDERS
            4 -> MuscleGroup.BICEPS
            5 -> MuscleGroup.TRICEPS
            6 -> MuscleGroup.FOREARMS
            7 -> MuscleGroup.ABS
            8 -> MuscleGroup.QUADS
            9 -> MuscleGroup.HAMSTRINGS
            10 -> MuscleGroup.GLUTES
            11 -> MuscleGroup.CALVES
            12 -> MuscleGroup.CARDIO
            else -> MuscleGroup.FULL_BODY
        }

        // Map wger equipment to our Equipment
        val equipment = when (wger.equipment.firstOrNull()) {
            1 -> Equipment.BODYWEIGHT
            2 -> Equipment.DUMBBELLS
            3 -> Equipment.BARBELL
            4 -> Equipment.KETTLEBELL
            5 -> Equipment.CABLE_MACHINE
            6 -> Equipment.RESISTANCE_BANDS
            7 -> Equipment.SMITH_MACHINE
            8 -> Equipment.PULL_UP_BAR
            9 -> Equipment.DIP_STATION
            else -> Equipment.OTHER
        }

        return Exercise(
            id = "wger_${wger.id}",
            name = wger.name,
            description = wger.description,
            muscleGroup = muscleGroup,
            secondaryMuscles = wger.muscles_secondary.map { mapMuscleGroup(it) },
            equipment = equipment,
            difficulty = Difficulty.INTERMEDIATE,
            exerciseType = ExerciseType.STRENGTH,
            instructions = wger.description.split("\n").filter { it.isNotBlank() }
        )
    }

    private fun mapMuscleGroup(id: Int): MuscleGroup {
        return when (id) {
            1 -> MuscleGroup.CHEST
            2 -> MuscleGroup.BACK
            3 -> MuscleGroup.SHOULDERS
            4 -> MuscleGroup.BICEPS
            5 -> MuscleGroup.TRICEPS
            6 -> MuscleGroup.FOREARMS
            7 -> MuscleGroup.ABS
            8 -> MuscleGroup.QUADS
            9 -> MuscleGroup.HAMSTRINGS
            10 -> MuscleGroup.GLUTES
            11 -> MuscleGroup.CALVES
            else -> MuscleGroup.FULL_BODY
        }
    }
}