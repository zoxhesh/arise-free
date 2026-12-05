package com.arisefree.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.arisefree.data.db.converters.Converters
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "workouts",
    foreignKeys = [
        ForeignKey(
            entity = Program::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("programId")]
)
@TypeConverters(Converters::class)
data class Workout(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val exercises: List<WorkoutExercise> = emptyList(),
    val estimatedDurationMinutes: Int = 0,
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val workoutType: WorkoutType = WorkoutType.STRENGTH,
    val targetMuscleGroups: List<MuscleGroup> = emptyList(),
    val equipmentNeeded: List<Equipment> = emptyList(),
    val isCustom: Boolean = false,
    val programId: String? = null,
    val weekNumber: Int = 0,
    val dayNumber: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class WorkoutExercise(
    val exerciseId: String,
    val exerciseName: String = "",
    val sets: Int = 3,
    val targetReps: Int = 10,
    val targetWeight: Double = 0.0,
    val targetRpe: Double = 0.0,
    val restTimeSeconds: Int = 90,
    val order: Int = 0,
    val notes: String = "",
    val isSuperset: Boolean = false,
    val supersetGroup: Int = 0
)

enum class WorkoutType(val displayName: String) {
    STRENGTH("Strength"),
    HIIT("HIIT"),
    CARDIO("Cardio"),
    YOGA("Yoga"),
    MOBILITY("Mobility"),
    STRETCHING("Stretching"),
    RECOVERY("Recovery"),
    WARMUP("Warm-up"),
    COOLDOWN("Cool-down"),
    CUSTOM("Custom")
}

@Serializable
@Entity(
    tableName = "programs",
    indices = [Index("difficulty"), Index("category")]
)
@TypeConverters(Converters::class)
data class Program(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val category: ProgramCategory = ProgramCategory.STRENGTH,
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val durationWeeks: Int = 4,
    val daysPerWeek: Int = 3,
    val workouts: List<String> = emptyList(), // Workout IDs
    val targetGoals: List<FitnessGoal> = emptyList(),
    val requiredEquipment: List<Equipment> = emptyList(),
    val isCustom: Boolean = false,
    val thumbnailUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ProgramCategory(val displayName: String) {
    STRENGTH("Strength"),
    HYPERTROPHY("Hypertrophy"),
    POWERLIFTING("Powerlifting"),
    BODYWEIGHT("Bodyweight"),
    HIIT("HIIT"),
    CARDIO("Cardio"),
    YOGA("Yoga"),
    MOBILITY("Mobility"),
    REHABILITATION("Rehabilitation"),
    BEGINNER("Beginner Friendly"),
    WOMEN("Women's Programs"),
    SENIOR("Senior Fitness")
}

enum class FitnessGoal(val displayName: String) {
    BUILD_MUSCLE("Build Muscle"),
    LOSE_FAT("Lose Fat"),
    GAIN_STRENGTH("Gain Strength"),
    IMPROVE_ENDURANCE("Improve Endurance"),
    INCREASE_FLEXIBILITY("Increase Flexibility"),
    REHABILITATION("Rehabilitation"),
    GENERAL_FITNESS("General Fitness"),
    SPORTS_PERFORMANCE("Sports Performance")
}