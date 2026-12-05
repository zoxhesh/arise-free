package com.arisefree.data.db.converters

import androidx.room.TypeConverter
import com.arisefree.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromMuscleGroupList(value: List<MuscleGroup>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toMuscleGroupList(value: String?): List<MuscleGroup> {
        val type = object : TypeToken<List<MuscleGroup>>() {}.type
        return gson.fromJson(value ?: "[]", type)
    }

    @TypeConverter
    fun fromEquipmentList(value: List<Equipment>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toEquipmentList(value: String?): List<Equipment> {
        val type = object : TypeToken<List<Equipment>>() {}.type
        return gson.fromJson(value ?: "[]", type)
    }

    @TypeConverter
    fun fromFitnessGoalList(value: List<FitnessGoal>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toFitnessGoalList(value: String?): List<FitnessGoal> {
        val type = object : TypeToken<List<FitnessGoal>>() {}.type
        return gson.fromJson(value ?: "[]", type)
    }

    @TypeConverter
    fun fromWorkoutExerciseList(value: List<WorkoutExercise>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toWorkoutExerciseList(value: String?): List<WorkoutExercise> {
        val type = object : TypeToken<List<WorkoutExercise>>() {}.type
        return gson.fromJson(value ?: "[]", type)
    }

    @TypeConverter
    fun fromCompletedExerciseList(value: List<CompletedExercise>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toCompletedExerciseList(value: String?): List<CompletedExercise> {
        val type = object : TypeToken<List<CompletedExercise>>() {}.type
        return gson.fromJson(value ?: "[]", type)
    }

    @TypeConverter
    fun fromBodyMeasurements(value: BodyMeasurements?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBodyMeasurements(value: String?): BodyMeasurements {
        val type = object : TypeToken<BodyMeasurements>() {}.type
        return gson.fromJson(value ?: "{}", type)
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value ?: "[]", type)
    }

    @TypeConverter
    fun fromDifficulty(value: Difficulty?): String {
        return value?.name ?: Difficulty.BEGINNER.name
    }

    @TypeConverter
    fun toDifficulty(value: String): Difficulty {
        return Difficulty.valueOf(value)
    }

    @TypeConverter
    fun fromExerciseType(value: ExerciseType?): String {
        return value?.name ?: ExerciseType.STRENGTH.name
    }

    @TypeConverter
    fun toExerciseType(value: String): ExerciseType {
        return ExerciseType.valueOf(value)
    }

    @TypeConverter
    fun fromWorkoutType(value: WorkoutType?): String {
        return value?.name ?: WorkoutType.STRENGTH.name
    }

    @TypeConverter
    fun toWorkoutType(value: String): WorkoutType {
        return WorkoutType.valueOf(value)
    }

    @TypeConverter
    fun fromProgramCategory(value: ProgramCategory?): String {
        return value?.name ?: ProgramCategory.STRENGTH.name
    }

    @TypeConverter
    fun toProgramCategory(value: String): ProgramCategory {
        return ProgramCategory.valueOf(value)
    }

    @TypeConverter
    fun fromGender(value: Gender?): String {
        return value?.name ?: Gender.NOT_SPECIFIED.name
    }

    @TypeConverter
    fun toGender(value: String): Gender {
        return Gender.valueOf(value)
    }

    @TypeConverter
    fun fromFitnessLevel(value: FitnessLevel?): String {
        return value?.name ?: FitnessLevel.BEGINNER.name
    }

    @TypeConverter
    fun toFitnessLevel(value: String): FitnessLevel {
        return FitnessLevel.valueOf(value)
    }

    @TypeConverter
    fun fromActivityLevel(value: ActivityLevel?): String {
        return value?.name ?: ActivityLevel.MODERATELY_ACTIVE.name
    }

    @TypeConverter
    fun toActivityLevel(value: String): ActivityLevel {
        return ActivityLevel.valueOf(value)
    }

    @TypeConverter
    fun fromUnitSystem(value: UnitSystem?): String {
        return value?.name ?: UnitSystem.METRIC.name
    }

    @TypeConverter
    fun toUnitSystem(value: String): UnitSystem {
        return UnitSystem.valueOf(value)
    }

    @TypeConverter
    fun fromThemePreference(value: ThemePreference?): String {
        return value?.name ?: ThemePreference.SYSTEM.name
    }

    @TypeConverter
    fun toThemePreference(value: String): ThemePreference {
        return ThemePreference.valueOf(value)
    }

    @TypeConverter
    fun fromFeeling(value: Feeling?): String {
        return value?.name ?: Feeling.GOOD.name
    }

    @TypeConverter
    fun toFeeling(value: String): Feeling {
        return Feeling.valueOf(value)
    }
}