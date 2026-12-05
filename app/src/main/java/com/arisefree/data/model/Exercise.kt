package com.arisefree.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.arisefree.data.db.converters.Converters
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "exercises")
@TypeConverters(Converters::class)
data class Exercise(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val muscleGroup: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: Equipment,
    val difficulty: Difficulty,
    val exerciseType: ExerciseType,
    val videoUrl: String = "",
    val gifUrl: String = "",
    val instructions: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class MuscleGroup(val displayName: String) {
    CHEST("Chest"), BACK("Back"), SHOULDERS("Shoulders"), BICEPS("Biceps"),
    TRICEPS("Triceps"), FOREARMS("Forearms"), ABS("Abs"), OBLIQUES("Obliques"),
    LOWER_BACK("Lower Back"), QUADS("Quads"), HAMSTRINGS("Hamstrings"),
    GLUTES("Glutes"), CALVES("Calves"), ABDUCTORS("Abductors"), ADDUCTORS("Adductors"),
    CARDIO("Cardio"), FULL_BODY("Full Body")
}

enum class Equipment(val displayName: String, val icon: String) {
    BODYWEIGHT("Bodyweight", "body"), DUMBBELLS("Dumbbells", "dumbbell"),
    BARBELL("Barbell", "barbell"), KETTLEBELL("Kettlebell", "kettlebell"),
    RESISTANCE_BANDS("Resistance Bands", "bands"), CABLE_MACHINE("Cable Machine", "cable"),
    SMITH_MACHINE("Smith Machine", "smith"), PULL_UP_BAR("Pull-up Bar", "pullup"),
    DIP_STATION("Dip Station", "dip"), BENCH("Bench", "bench"),
    INCLINE_BENCH("Incline Bench", "bench_incline"), DECLINE_BENCH("Decline Bench", "bench_decline"),
    LEG_PRESS("Leg Press", "leg_press"), LEG_EXTENSION("Leg Extension", "leg_extension"),
    LEG_CURL("Leg Curl", "leg_curl"), CARDIO_MACHINE("Cardio Machine", "treadmill"),
    YOGA_MAT("Yoga Mat", "mat"), FOAM_ROLLER("Foam Roller", "roller"), OTHER("Other", "equipment")
}

enum class Difficulty(val displayName: String, val level: Int) {
    BEGINNER("Beginner", 1), INTERMEDIATE("Intermediate", 2), ADVANCED("Advanced", 3)
}

enum class ExerciseType(val displayName: String) {
    STRENGTH("Strength"), CARDIO("Cardio"), FLEXIBILITY("Flexibility"),
    MOBILITY("Mobility"), PLYOMETRICS("Plyometrics"), ISOMETRIC("Isometric"),
    REHABILITATION("Rehabilitation")
}