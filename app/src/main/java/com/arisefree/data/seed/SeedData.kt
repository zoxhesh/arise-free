package com.arisefree.data.seed

import com.arisefree.data.model.*
import java.util.UUID

object SeedData {

    fun generateExercises(): List<Exercise> {
        return listOf(
            // Chest Exercises
            Exercise(
                id = "ex_chest_1",
                name = "Push-Up",
                description = "Classic bodyweight chest exercise",
                muscleGroup = MuscleGroup.CHEST,
                secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
                equipment = Equipment.BODYWEIGHT,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Start in plank position with hands slightly wider than shoulders",
                    "Lower body until chest nearly touches floor",
                    "Push back up to starting position",
                    "Keep core tight throughout movement"
                ),
                tips = listOf(
                    "Keep elbows at 45-degree angle",
                    "Don't let hips sag",
                    "Full range of motion for best results"
                )
            ),
            Exercise(
                id = "ex_chest_2",
                name = "Dumbbell Bench Press",
                description = "Dumbbell variation of the classic bench press",
                muscleGroup = MuscleGroup.CHEST,
                secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
                equipment = Equipment.DUMBBELLS,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Lie on flat bench with dumbbells at chest level",
                    "Press dumbbells up until arms are extended",
                    "Lower with control to chest level",
                    "Repeat for desired reps"
                ),
                tips = listOf(
                    "Keep wrists straight",
                    "Don't lock elbows at top",
                    "Control the eccentric phase"
                )
            ),
            Exercise(
                id = "ex_chest_3",
                name = "Incline Dumbbell Press",
                description = "Targets upper chest with incline bench",
                muscleGroup = MuscleGroup.CHEST,
                secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
                equipment = Equipment.DUMBBELLS,
                difficulty = Difficulty.INTERMEDIATE,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Set bench to 30-45 degree incline",
                    "Lie back with dumbbells at chest level",
                    "Press up and slightly together",
                    "Lower with control"
                ),
                tips = listOf(
                    "Don't go too steep (targets shoulders more)",
                    "Squeeze chest at top",
                    "Keep shoulder blades retracted"
                )
            ),

            // Back Exercises
            Exercise(
                id = "ex_back_1",
                name = "Pull-Up",
                description = "Ultimate bodyweight back exercise",
                muscleGroup = MuscleGroup.BACK,
                secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS),
                equipment = Equipment.PULL_UP_BAR,
                difficulty = Difficulty.INTERMEDIATE,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Hang from bar with hands slightly wider than shoulders",
                    "Pull body up until chin clears bar",
                    "Lower with control to dead hang",
                    "Repeat for desired reps"
                ),
                tips = listOf(
                    "Use full range of motion",
                    "Don't kip or swing",
                    "Engage lats before pulling"
                )
            ),
            Exercise(
                id = "ex_back_2",
                name = "Bent-Over Row",
                description = "Compound row for back thickness",
                muscleGroup = MuscleGroup.BACK,
                secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS, MuscleGroup.LOWER_BACK),
                equipment = Equipment.BARBELL,
                difficulty = Difficulty.INTERMEDIATE,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Hinge at hips, back flat, barbell hanging",
                    "Pull bar to lower chest/upper abs",
                    "Squeeze shoulder blades together",
                    "Lower with control"
                ),
                tips = listOf(
                    "Keep back flat throughout",
                    "Don't use momentum",
                    "Pull with elbows, not hands"
                )
            ),
            Exercise(
                id = "ex_back_3",
                name = "Single-Arm Dumbbell Row",
                description = "Unilateral row for back symmetry",
                muscleGroup = MuscleGroup.BACK,
                secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS),
                equipment = Equipment.DUMBBELLS,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Place one knee and hand on bench",
                    "Row dumbbell to hip with other arm",
                    "Keep back flat and core tight",
                    "Lower with control"
                ),
                tips = listOf(
                    "Don't rotate torso",
                    "Pull to hip, not chest",
                    "Full stretch at bottom"
                )
            ),

            // Shoulders
            Exercise(
                id = "ex_shoulders_1",
                name = "Overhead Press",
                description = "Classic standing shoulder press",
                muscleGroup = MuscleGroup.SHOULDERS,
                secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.UPPER_CHEST),
                equipment = Equipment.BARBELL,
                difficulty = Difficulty.INTERMEDIATE,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Stand with barbell at shoulder level",
                    "Press overhead until arms locked",
                    "Lower to shoulders with control",
                    "Keep core tight"
                ),
                tips = listOf(
                    "Don't lean back excessively",
                    "Press in slight arc",
                    "Lock out at top"
                )
            ),
            Exercise(
                id = "ex_shoulders_2",
                name = "Lateral Raise",
                description = "Isolation for side delts",
                muscleGroup = MuscleGroup.SHOULDERS,
                secondaryMuscles = emptyList(),
                equipment = Equipment.DUMBBELLS,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Stand with dumbbells at sides",
                    "Raise arms out to sides until parallel",
                    "Lead with elbows, not hands",
                    "Lower with control"
                ),
                tips = listOf(
                    "Slight bend in elbows",
                    "Don't raise above shoulder height",
                    "Use light weight, strict form"
                )
            ),

            // Legs
            Exercise(
                id = "ex_legs_1",
                name = "Barbell Squat",
                description = "King of leg exercises",
                muscleGroup = MuscleGroup.QUADS,
                secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES, MuscleGroup.LOWER_BACK),
                equipment = Equipment.BARBELL,
                difficulty = Difficulty.ADVANCED,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Bar on upper traps, feet shoulder-width",
                    "Squat down until thighs parallel",
                    "Drive through heels to stand",
                    "Keep chest up, knees tracking toes"
                ),
                tips = listOf(
                    "Break at hips and knees simultaneously",
                    "Don't let knees cave in",
                    "Full depth for best results"
                )
            ),
            Exercise(
                id = "ex_legs_2",
                name = "Romanian Deadlift",
                description = "Hamstring and glute focused hinge",
                muscleGroup = MuscleGroup.HAMSTRINGS,
                secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.LOWER_BACK),
                equipment = Equipment.BARBELL,
                difficulty = Difficulty.INTERMEDIATE,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Hold barbell at hip level, slight knee bend",
                    "Hinge at hips, push butt back",
                    "Lower until hamstring stretch",
                    "Drive hips forward to stand"
                ),
                tips = listOf(
                    "Keep bar close to legs",
                    "Don't round lower back",
                    "Feel stretch in hamstrings"
                )
            ),
            Exercise(
                id = "ex_legs_3",
                name = "Walking Lunges",
                description = "Unilateral leg exercise for balance",
                muscleGroup = MuscleGroup.QUADS,
                secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS),
                equipment = Equipment.BODYWEIGHT,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Step forward into lunge position",
                    "Lower until both knees at 90 degrees",
                    "Push off back foot to step forward",
                    "Alternate legs"
                ),
                tips = listOf(
                    "Keep front knee over ankle",
                    "Don't let back knee touch ground",
                    "Keep torso upright"
                )
            ),

            // Arms
            Exercise(
                id = "ex_arms_1",
                name = "Bicep Curl",
                description = "Classic bicep isolation",
                muscleGroup = MuscleGroup.BICEPS,
                secondaryMuscles = listOf(MuscleGroup.FOREARMS),
                equipment = Equipment.DUMBBELLS,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Stand with dumbbells at sides, palms forward",
                    "Curl weights to shoulders",
                    "Squeeze biceps at top",
                    "Lower with control"
                ),
                tips = listOf(
                    "Keep elbows pinned to sides",
                    "Don't swing weights",
                    "Full extension at bottom"
                )
            ),
            Exercise(
                id = "ex_arms_2",
                name = "Tricep Dip",
                description = "Bodyweight tricep exercise",
                muscleGroup = MuscleGroup.TRICEPS,
                secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.CHEST),
                equipment = Equipment.DIP_STATION,
                difficulty = Difficulty.INTERMEDIATE,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Support body on parallel bars",
                    "Lower until upper arms parallel",
                    "Press back up to straight arms",
                    "Keep elbows tucked"
                ),
                tips = listOf(
                    "Lean forward slightly for chest focus",
                    "Stay upright for tricep focus",
                    "Don't go too deep if shoulders hurt"
                )
            ),

            // Core
            Exercise(
                id = "ex_core_1",
                name = "Plank",
                description = "Isometric core stability exercise",
                muscleGroup = MuscleGroup.ABS,
                secondaryMuscles = listOf(MuscleGroup.OBLIQUES, MuscleGroup.LOWER_BACK),
                equipment = Equipment.BODYWEIGHT,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.ISOMETRIC,
                instructions = listOf(
                    "Forearms on ground, elbows under shoulders",
                    "Body in straight line head to heels",
                    "Engage core, glutes, quads",
                    "Hold for time"
                ),
                tips = listOf(
                    "Don't let hips sag or pike",
                    "Breathe normally",
                    "Quality over duration"
                )
            ),
            Exercise(
                id = "ex_core_2",
                name = "Hanging Leg Raise",
                description = "Advanced core exercise",
                muscleGroup = MuscleGroup.ABS,
                secondaryMuscles = listOf(MuscleGroup.HIP_FLEXORS),
                equipment = Equipment.PULL_UP_BAR,
                difficulty = Difficulty.ADVANCED,
                exerciseType = ExerciseType.STRENGTH,
                instructions = listOf(
                    "Hang from bar with straight arms",
                    "Raise legs to parallel (or higher)",
                    "Control descent",
                    "Don't swing"
                ),
                tips = listOf(
                    "Keep legs straight for max difficulty",
                    "Bent knees for easier version",
                    "Engage lats to stabilize"
                )
            ),

            // Cardio
            Exercise(
                id = "ex_cardio_1",
                name = "Running",
                description = "Classic cardiovascular exercise",
                muscleGroup = MuscleGroup.CARDIO,
                secondaryMuscles = listOf(MuscleGroup.CALVES, MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS),
                equipment = Equipment.CARDIO_MACHINE,
                difficulty = Difficulty.BEGINNER,
                exerciseType = ExerciseType.CARDIO,
                instructions = listOf(
                    "Start with walk/jog intervals",
                    "Gradually increase running time",
                    "Maintain conversational pace",
                    "Cool down with walking"
                ),
                tips = listOf(
                    "Land midfoot, not heel",
                    "Keep shoulders relaxed",
                    "Arms at 90 degrees"
                )
            ),
            Exercise(
                id = "ex_cardio_2",
                name = "Burpee",
                description = "Full-body high-intensity exercise",
                muscleGroup = MuscleGroup.CARDIO,
                secondaryMuscles = listOf(MuscleGroup.FULL_BODY),
                equipment = Equipment.BODYWEIGHT,
                difficulty = Difficulty.ADVANCED,
                exerciseType = ExerciseType.PLYOMETRICS,
                instructions = listOf(
                    "Start standing, drop to squat",
                    "Kick feet back to plank",
                    "Do push-up (optional)",
                    "Jump feet to hands, jump up"
                ),
                tips = listOf(
                    "Modify by stepping back instead of jumping",
                    "Remove push-up for easier version",
                    "Land softly on joints"
                )
            )
        )
    }

    fun generatePrograms(): List<Program> {
        val now = System.currentTimeMillis()
        return listOf(
            Program(
                id = "prog_beginner_1",
                name = "Beginner Full Body",
                description = "Perfect for beginners - 3 days per week full body workouts",
                category = ProgramCategory.BEGINNER,
                difficulty = Difficulty.BEGINNER,
                durationWeeks = 8,
                daysPerWeek = 3,
                workouts = listOf("wb_beginner_a", "wb_beginner_b", "wb_beginner_c"),
                targetGoals = listOf(FitnessGoal.GENERAL_FITNESS, FitnessGoal.BUILD_MUSCLE),
                requiredEquipment = listOf(Equipment.BODYWEIGHT, Equipment.DUMBBELLS),
                thumbnailUrl = ""
            ),
            Program(
                id = "prog_strength_1",
                name = "Strength Builder 5x5",
                description = "Classic 5x5 strength program focusing on compound lifts",
                category = ProgramCategory.STRENGTH,
                difficulty = Difficulty.INTERMEDIATE,
                durationWeeks = 12,
                daysPerWeek = 3,
                workouts = listOf("wb_strength_a", "wb_strength_b"),
                targetGoals = listOf(FitnessGoal.GAIN_STRENGTH, FitnessGoal.BUILD_MUSCLE),
                requiredEquipment = listOf(Equipment.BARBELL, Equipment.BENCH, Equipment.PULL_UP_BAR),
                thumbnailUrl = ""
            ),
            Program(
                id = "prog_hypertrophy_1",
                name = "Push/Pull/Legs",
                description = "6-day PPL split for muscle growth",
                category = ProgramCategory.HYPERTROPHY,
                difficulty = Difficulty.INTERMEDIATE,
                durationWeeks = 12,
                daysPerWeek = 6,
                workouts = listOf("wb_push", "wb_pull", "wb_legs"),
                targetGoals = listOf(FitnessGoal.BUILD_MUSCLE, FitnessGoal.GAIN_STRENGTH),
                requiredEquipment = listOf(Equipment.BARBELL, Equipment.DUMBBELLS, Equipment.CABLE_MACHINE, Equipment.BENCH),
                thumbnailUrl = ""
            ),
            Program(
                id = "prog_bodyweight_1",
                name = "Bodyweight Mastery",
                description = "No equipment needed - build strength with bodyweight",
                category = ProgramCategory.BODYWEIGHT,
                difficulty = Difficulty.BEGINNER,
                durationWeeks = 8,
                daysPerWeek = 4,
                workouts = listOf("wb_bw_upper", "wb_bw_lower", "wb_bw_core", "wb_bw_full"),
                targetGoals = listOf(FitnessGoal.GENERAL_FITNESS, FitnessGoal.BUILD_MUSCLE),
                requiredEquipment = listOf(Equipment.BODYWEIGHT, Equipment.PULL_UP_BAR),
                thumbnailUrl = ""
            ),
            Program(
                id = "prog_hiit_1",
                name = "HIIT Fat Loss",
                description = "High-intensity interval training for fat loss",
                category = ProgramCategory.HIIT,
                difficulty = Difficulty.INTERMEDIATE,
                durationWeeks = 6,
                daysPerWeek = 4,
                workouts = listOf("wb_hiit_1", "wb_hiit_2", "wb_hiit_3", "wb_hiit_4"),
                targetGoals = listOf(FitnessGoal.LOSE_FAT, FitnessGoal.IMPROVE_ENDURANCE),
                requiredEquipment = listOf(Equipment.BODYWEIGHT, Equipment.DUMBBELLS),
                thumbnailUrl = ""
            ),
            Program(
                id = "prog_yoga_1",
                name = "Yoga for Lifters",
                description = "Mobility and recovery focused yoga",
                category = ProgramCategory.YOGA,
                difficulty = Difficulty.BEGINNER,
                durationWeeks = 4,
                daysPerWeek = 3,
                workouts = listOf("wb_yoga_flow", "wb_yoga_mobility", "wb_yoga_recovery"),
                targetGoals = listOf(FitnessGoal.INCREASE_FLEXIBILITY, FitnessGoal.REHABILITATION),
                requiredEquipment = listOf(Equipment.YOGA_MAT),
                thumbnailUrl = ""
            )
        )
    }

    fun generateWorkouts(): List<Workout> {
        return listOf(
            // Beginner Full Body A
            Workout(
                id = "wb_beginner_a",
                name = "Full Body A",
                description = "Beginner full body workout A",
                exercises = listOf(
                    WorkoutExercise(exerciseId = "ex_legs_1", exerciseName = "Barbell Squat", sets = 3, targetReps = 10, targetWeight = 0, restTimeSeconds = 120, order = 0),
                    WorkoutExercise(exerciseId = "ex_chest_2", exerciseName = "Dumbbell Bench Press", sets = 3, targetReps = 10, targetWeight = 0, restTimeSeconds = 90, order = 1),
                    WorkoutExercise(exerciseId = "ex_back_3", exerciseName = "Single-Arm Dumbbell Row", sets = 3, targetReps = 12, targetWeight = 0, restTimeSeconds = 90, order = 2),
                    WorkoutExercise(exerciseId = "ex_shoulders_1", exerciseName = "Overhead Press", sets = 3, targetReps = 10, targetWeight = 0, restTimeSeconds = 90, order = 3),
                    WorkoutExercise(exerciseId = "ex_core_1", exerciseName = "Plank", sets = 3, targetReps = 30, targetWeight = 0, restTimeSeconds = 60, order = 4),
                ),
                estimatedDurationMinutes = 45,
                difficulty = Difficulty.BEGINNER,
                workoutType = WorkoutType.STRENGTH,
                targetMuscleGroups = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ABS),
                equipmentNeeded = listOf(Equipment.BARBELL, Equipment.DUMBBELLS),
                isCustom = false
            ),
            // Beginner Full Body B
            Workout(
                id = "wb_beginner_b",
                name = "Full Body B",
                description = "Beginner full body workout B",
                exercises = listOf(
                    WorkoutExercise(exerciseId = "ex_legs_2", exerciseName = "Romanian Deadlift", sets = 3, targetReps = 10, targetWeight = 0, restTimeSeconds = 120, order = 0),
                    WorkoutExercise(exerciseId = "ex_chest_1", exerciseName = "Push-Up", sets = 3, targetReps = 12, targetWeight = 0, restTimeSeconds = 90, order = 1),
                    WorkoutExercise(exerciseId = "ex_back_1", exerciseName = "Pull-Up", sets = 3, targetReps = 8, targetWeight = 0, restTimeSeconds = 120, order = 2),
                    WorkoutExercise(exerciseId = "ex_shoulders_2", exerciseName = "Lateral Raise", sets = 3, targetReps = 15, targetWeight = 0, restTimeSeconds = 60, order = 3),
                    WorkoutExercise(exerciseId = "ex_arms_1", exerciseName = "Bicep Curl", sets = 3, targetReps = 12, targetWeight = 0, restTimeSeconds = 60, order = 4),
                ),
                estimatedDurationMinutes = 45,
                difficulty = Difficulty.BEGINNER,
                workoutType = WorkoutType.STRENGTH,
                targetMuscleGroups = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS),
                equipmentNeeded = listOf(Equipment.BARBELL, Equipment.BODYWEIGHT, Equipment.DUMBBELLS, Equipment.PULL_UP_BAR),
                isCustom = false
            ),
            // Strength 5x5 A
            Workout(
                id = "wb_strength_a",
                name = "Strength A",
                description = "5x5 Squat, Bench, Row",
                exercises = listOf(
                    WorkoutExercise(exerciseId = "ex_legs_1", exerciseName = "Barbell Squat", sets = 5, targetReps = 5, targetWeight = 0, restTimeSeconds = 180, order = 0),
                    WorkoutExercise(exerciseId = "ex_chest_2", exerciseName = "Dumbbell Bench Press", sets = 5, targetReps = 5, targetWeight = 0, restTimeSeconds = 180, order = 1),
                    WorkoutExercise(exerciseId = "ex_back_2", exerciseName = "Bent-Over Row", sets = 5, targetReps = 5, targetWeight = 0, restTimeSeconds = 180, order = 2),
                ),
                estimatedDurationMinutes = 60,
                difficulty = Difficulty.INTERMEDIATE,
                workoutType = WorkoutType.STRENGTH,
                targetMuscleGroups = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.BACK),
                equipmentNeeded = listOf(Equipment.BARBELL, Equipment.DUMBBELLS, Equipment.BENCH),
                isCustom = false
            ),
            // Push Workout
            Workout(
                id = "wb_push",
                name = "Push Day",
                description = "Chest, Shoulders, Triceps",
                exercises = listOf(
                    WorkoutExercise(exerciseId = "ex_chest_2", exerciseName = "Dumbbell Bench Press", sets = 4, targetReps = 8, targetWeight = 0, restTimeSeconds = 120, order = 0),
                    WorkoutExercise(exerciseId = "ex_chest_3", exerciseName = "Incline Dumbbell Press", sets = 3, targetReps = 10, targetWeight = 0, restTimeSeconds = 90, order = 1),
                    WorkoutExercise(exerciseId = "ex_shoulders_1", exerciseName = "Overhead Press", sets = 3, targetReps = 8, targetWeight = 0, restTimeSeconds = 120, order = 2),
                    WorkoutExercise(exerciseId = "ex_shoulders_2", exerciseName = "Lateral Raise", sets = 3, targetReps = 15, targetWeight = 0, restTimeSeconds = 60, order = 3),
                    WorkoutExercise(exerciseId = "ex_arms_2", exerciseName = "Tricep Dip", sets = 3, targetReps = 10, targetWeight = 0, restTimeSeconds = 90, order = 4),
                ),
                estimatedDurationMinutes = 55,
                difficulty = Difficulty.INTERMEDIATE,
                workoutType = WorkoutType.STRENGTH,
                targetMuscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
                equipmentNeeded = listOf(Equipment.DUMBBELLS, Equipment.DIP_STATION, Equipment.BENCH),
                isCustom = false
            ),
            // HIIT Workout
            Workout(
                id = "wb_hiit_1",
                name = "HIIT Full Body",
                description = "20-minute high-intensity interval training",
                exercises = listOf(
                    WorkoutExercise(exerciseId = "ex_cardio_2", exerciseName = "Burpee", sets = 4, targetReps = 10, targetWeight = 0, restTimeSeconds = 60, order = 0),
                    WorkoutExercise(exerciseId = "ex_legs_3", exerciseName = "Walking Lunges", sets = 4, targetReps = 20, targetWeight = 0, restTimeSeconds = 60, order = 1),
                    WorkoutExercise(exerciseId = "ex_chest_1", exerciseName = "Push-Up", sets = 4, targetReps = 15, targetWeight = 0, restTimeSeconds = 60, order = 2),
                    WorkoutExercise(exerciseId = "ex_core_1", exerciseName = "Plank", sets = 4, targetReps = 45, targetWeight = 0, restTimeSeconds = 60, order = 3),
                ),
                estimatedDurationMinutes = 20,
                difficulty = Difficulty.INTERMEDIATE,
                workoutType = WorkoutType.HIIT,
                targetMuscleGroups = listOf(MuscleGroup.FULL_BODY),
                equipmentNeeded = listOf(Equipment.BODYWEIGHT),
                isCustom = false
            ),
            // Yoga Flow
            Workout(
                id = "wb_yoga_flow",
                name = "Morning Yoga Flow",
                description = "Gentle morning yoga for mobility",
                exercises = listOf(
                    WorkoutExercise(exerciseId = "ex_core_1", exerciseName = "Plank", sets = 3, targetReps = 30, targetWeight = 0, restTimeSeconds = 30, order = 0),
                ),
                estimatedDurationMinutes = 20,
                difficulty = Difficulty.BEGINNER,
                workoutType = WorkoutType.YOGA,
                targetMuscleGroups = listOf(MuscleGroup.ABS, MuscleGroup.FULL_BODY),
                equipmentNeeded = listOf(Equipment.YOGA_MAT),
                isCustom = false
            )
        )
    }

    fun generateAchievements(): List<Achievement> {
        return listOf(
            Achievement(
                id = "ach_first_workout",
                type = AchievementType.FIRST_WORKOUT,
                title = "First Steps",
                description = "Complete your first workout",
                iconName = "fitness_center",
                target = 1
            ),
            Achievement(
                id = "ach_7_streak",
                type = AchievementType.WORKOUT_STREAK,
                title = "Week Warrior",
                description = "Workout 7 days in a row",
                iconName = "local_fire_department",
                target = 7
            ),
            Achievement(
                id = "ach_30_streak",
                type = AchievementType.WORKOUT_STREAK,
                title = "Monthly Master",
                description = "Workout 30 days in a row",
                iconName = "local_fire_department",
                target = 30
            ),
            Achievement(
                id = "ach_10_workouts",
                type = AchievementType.TOTAL_WORKOUTS,
                title = "Getting Started",
                description = "Complete 10 workouts",
                iconName = "format_list_numbered",
                target = 10
            ),
            Achievement(
                id = "ach_50_workouts",
                type = AchievementType.TOTAL_WORKOUTS,
                title = "Consistency King",
                description = "Complete 50 workouts",
                iconName = "format_list_numbered",
                target = 50
            ),
            Achievement(
                id = "ach_100_workouts",
                type = AchievementType.TOTAL_WORKOUTS,
                title = "Centurion",
                description = "Complete 100 workouts",
                iconName = "format_list_numbered",
                target = 100
            ),
            Achievement(
                id = "ach_bodyweight_goal",
                type = AchievementType.BODY_WEIGHT_GOAL,
                title = "Weight Goal Achieved",
                description = "Reach your target body weight",
                iconName = "monitor_weight",
                target = 1
            ),
            Achievement(
                id = "ach_program_complete",
                type = AchievementType.PROGRAM_COMPLETION,
                title = "Program Graduate",
                description = "Complete your first program",
                iconName = "check_circle",
                target = 1
            ),
            Achievement(
                id = "ach_custom_workout",
                type = AchievementType.CUSTOM_WORKOUT_CREATED,
                title = "Creator",
                description = "Create your first custom workout",
                iconName = "create",
                target = 1
            ),
            Achievement(
                id = "ach_exercise_variety",
                type = AchievementType.EXERCISE_VARIETY,
                title = "Exercise Explorer",
                description = "Perform 20 different exercises",
                iconName = "fitness_center",
                target = 20
            ),
            Achievement(
                id = "ach_early_bird",
                type = AchievementType.EARLY_BIRD,
                title = "Early Bird",
                description = "Workout before 7 AM 10 times",
                iconName = "wb_sunny",
                target = 10
            ),
            Achievement(
                id = "ach_night_owl",
                type = AchievementType.NIGHT_OWL,
                title = "Night Owl",
                description = "Workout after 9 PM 10 times",
                iconName = "nightlight",
                target = 10
            ),
            Achievement(
                id = "ach_weekend_warrior",
                type = AchievementType.WEEKEND_WARRIOR,
                title = "Weekend Warrior",
                description = "Workout every weekend for a month",
                iconName = "weekend",
                target = 8
            ),
            Achievement(
                id = "ach_consistency_king",
                type = AchievementType.CONSISTENCY_KING,
                title = "Consistency King",
                description = "Workout 3+ times/week for 12 weeks",
                iconName = "star",
                target = 36
            )
        )
    }
}