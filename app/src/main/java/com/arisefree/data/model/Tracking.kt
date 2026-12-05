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
    tableName = "workout_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Workout::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("workoutId"), Index("startTime"), Index("userId")]
)
@TypeConverters(Converters::class)
data class WorkoutSession(
    @PrimaryKey val id: String,
    val workoutId: String?,
    val userId: String = "default",
    val name: String = "",
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long = 0,
    val durationSeconds: Int = 0,
    val completedExercises: List<CompletedExercise> = emptyList(),
    val totalVolume: Double = 0.0,
    val totalSets: Int = 0,
    val totalReps: Int = 0,
    val caloriesBurned: Int = 0,
    val notes: String = "",
    val rating: Int = 0, // 1-5
    val feeling: Feeling = Feeling.GOOD,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CompletedExercise(
    val exerciseId: String,
    val exerciseName: String,
    val sets: List<SetLog> = emptyList(),
    val supersetGroup: Int = 0
)

@Serializable
@Entity(
    tableName = "set_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
@TypeConverters(Converters::class)
data class SetLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String = "",
    val setNumber: Int,
    val weight: Double = 0.0,
    val reps: Int = 0,
    val rpe: Double = 0.0,
    val restTimeSeconds: Int = 0,
    val isCompleted: Boolean = true,
    val isWarmup: Boolean = false,
    val isDropSet: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "body_measurements",
    indices = [Index("userId"), Index("date")]
)
@TypeConverters(Converters::class)
data class BodyMeasurement(
    @PrimaryKey val id: String,
    val userId: String = "default",
    val date: Long = System.currentTimeMillis(),
    val weight: Double = 0.0, // kg
    val bodyFatPercentage: Double = 0.0,
    val muscleMass: Double = 0.0,
    val waterPercentage: Double = 0.0,
    val boneMass: Double = 0.0,
    val bmi: Double = 0.0,
    val measurements: BodyMeasurements = BodyMeasurements(),
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class BodyMeasurements(
    val chest: Double = 0.0,
    val waist: Double = 0.0,
    val hips: Double = 0.0,
    val leftArm: Double = 0.0,
    val rightArm: Double = 0.0,
    val leftForearm: Double = 0.0,
    val rightForearm: Double = 0.0,
    val leftThigh: Double = 0.0,
    val rightThigh: Double = 0.0,
    val leftCalf: Double = 0.0,
    val rightCalf: Double = 0.0,
    val neck: Double = 0.0,
    val shoulders: Double = 0.0
)

@Serializable
@Entity(
    tableName = "progress_photos",
    indices = [Index("userId"), Index("date")]
)
@TypeConverters(Converters::class)
data class ProgressPhoto(
    @PrimaryKey val id: String,
    val userId: String = "default",
    val date: Long = System.currentTimeMillis(),
    val uri: String = "",
    val tags: List<String> = emptyList(), // FRONT, BACK, SIDE, PROGRESS
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class Feeling(val displayName: String, val emoji: String) {
    AMAZING("Amazing", "😄"),
    GOOD("Good", "😊"),
    OKAY("Okay", "😐"),
    TIRED("Tired", "😫"),
    EXHAUSTED("Exhausted", "😵")
}

@Serializable
@Entity(
    tableName = "user_profiles",
    indices = [Index("userId")]
)
@TypeConverters(Converters::class)
data class UserProfile(
    @PrimaryKey val userId: String = "default",
    val name: String = "",
    val email: String = "",
    val dateOfBirth: Long = 0,
    val gender: Gender = Gender.NOT_SPECIFIED,
    val height: Double = 0.0, // cm
    val weight: Double = 0.0, // kg
    val fitnessLevel: FitnessLevel = FitnessLevel.BEGINNER,
    val primaryGoal: FitnessGoal = FitnessGoal.GENERAL_FITNESS,
    val secondaryGoals: List<FitnessGoal> = emptyList(),
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val availableEquipment: List<Equipment> = emptyList(),
    val preferredUnits: UnitSystem = UnitSystem.METRIC,
    val workoutRemindersEnabled: Boolean = true,
    val workoutReminderTime: String = "18:00",
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val language: String = "en",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class Gender(val displayName: String) {
    MALE("Male"),
    FEMALE("Female"),
    NON_BINARY("Non-binary"),
    PREFER_NOT_TO_SAY("Prefer not to say"),
    NOT_SPECIFIED("Not specified")
}

enum class FitnessLevel(val displayName: String, val level: Int) {
    BEGINNER("Beginner", 1),
    NOVICE("Novice", 2),
    INTERMEDIATE("Intermediate", 3),
    ADVANCED("Advanced", 4),
    ELITE("Elite", 5)
}

enum class ActivityLevel(val displayName: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHTLY_ACTIVE("Lightly Active", 1.375),
    MODERATELY_ACTIVE("Moderately Active", 1.55),
    VERY_ACTIVE("Very Active", 1.725),
    EXTREMELY_ACTIVE("Extremely Active", 1.9)
}

enum class UnitSystem(val displayName: String, val weightUnit: String, val heightUnit: String) {
    METRIC("Metric", "kg", "cm"),
    IMPERIAL("Imperial", "lb", "ft/in")
}

enum class ThemePreference(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

@Serializable
@Entity(tableName = "achievements")
@TypeConverters(Converters::class)
data class Achievement(
    @PrimaryKey val id: String,
    val type: AchievementType,
    val title: String,
    val description: String,
    val iconName: String,
    val progress: Int = 0,
    val target: Int = 1,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class AchievementType {
    FIRST_WORKOUT,
    WORKOUT_STREAK,
    TOTAL_WORKOUTS,
    TOTAL_VOLUME,
    PR_BENCH_PRESS,
    PR_SQUAT,
    PR_DEADLIFT,
    BODY_WEIGHT_GOAL,
    BODY_FAT_GOAL,
    PROGRAM_COMPLETION,
    CUSTOM_WORKOUT_CREATED,
    EXERCISE_VARIETY,
    EARLY_BIRD,
    NIGHT_OWL,
    WEEKEND_WARRIOR,
    CONSISTENCY_KING
}

@Serializable
@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)