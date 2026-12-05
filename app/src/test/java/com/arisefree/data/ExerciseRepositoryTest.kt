package com.arisefree.data

import com.arisefree.data.model.Exercise
import com.arisefree.data.model.MuscleGroup
import com.arisefree.data.model.Equipment
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.ExerciseType
import com.arisefree.data.repository.ExerciseRepository
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Test
import org.junit.Assert.*

class ExerciseRepositoryTest {

    @Test
    fun testExerciseCreation() {
        runBlockingTest {
            val exercise = Exercise(
                id = "test_1",
                name = "Test Exercise",
                description = "A test exercise",
                muscleGroup = MuscleGroup.CHEST,
                secondaryMuscles = listOf(MuscleGroup.TRICEPS),
                equipment = Equipment.DUMBBELLS,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf("Step 1", "Step 2"),
                tips = listOf("Tip 1")
            )

            assertEquals("test_1", exercise.id)
            assertEquals("Test Exercise", exercise.name)
            assertEquals(MuscleGroup.CHEST, exercise.muscleGroup)
            assertEquals(Equipment.DUMBBELLS, exercise.equipment)
            assertEquals(Difficulty.BEGINNER, exercise.difficulty)
            assertEquals(ExerciseType.STRENGTH, exercise.exerciseType)
            assertEquals(2, exercise.instructions.size)
            assertEquals(1, exercise.tips.size)
        }
    }

    @Test
    fun testExerciseEnums() {
        runBlockingTest {
            // Test MuscleGroup enum
            assertEquals("Chest", MuscleGroup.CHEST.displayName)
            assertEquals("Back", MuscleGroup.BACK.displayName)

            // Test Equipment enum
            assertEquals("Dumbbells", Equipment.DUMBBELLS.displayName)
            assertEquals("Bodyweight", Equipment.BODYWEIGHT.displayName)

            // Test Difficulty enum
            assertEquals("Beginner", Difficulty.BEGINNER.displayName)
            assertEquals(1, Difficulty.BEGINNER.level)
            assertEquals("Intermediate", Difficulty.INTERMEDIATE.displayName)
            assertEquals(2, Difficulty.INTERMEDIATE.level)

            // Test ExerciseType enum
            assertEquals("Strength", ExerciseType.STRENGTH.displayName)
            assertEquals("Cardio", ExerciseType.CARDIO.displayName)
        }
    }
}