package com.arisefree.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.arisefree.presentation.home.HomeScreen
import com.arisefree.presentation.onboarding.OnboardingScreen
import com.arisefree.presentation.programs.ProgramsScreen
import com.arisefree.presentation.programs.ProgramDetailScreen
import com.arisefree.presentation.workout.WorkoutPlayerScreen
import com.arisefree.presentation.workout.WorkoutDetailScreen
import com.arisefree.presentation.exercise.ExerciseLibraryScreen
import com.arisefree.presentation.exercise.ExerciseDetailScreen
import com.arisefree.presentation.progress.ProgressScreen
import com.arisefree.presentation.profile.ProfileScreen
import com.arisefree.presentation.settings.SettingsScreen
import com.arisefree.presentation.customworkout.CustomWorkoutBuilderScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = NavRoutes.ONBOARDING
) {
    NavHost(navController, startDestination) {
        composable(NavRoutes.ONBOARDING) {
            OnboardingScreen(onFinish = { navController.navigate(NavRoutes.HOME) { popUpTo(NavRoutes.ONBOARDING) { inclusive = true } } })
        }

        composable(NavRoutes.HOME) {
            HomeScreen(
                onProgramClick = { id -> navController.navigate("${NavRoutes.PROGRAM_DETAIL}/$id") },
                onWorkoutClick = { id -> navController.navigate("${NavRoutes.WORKOUT_DETAIL}/$id") },
                onContinueWorkout = { sessionId -> navController.navigate("${NavRoutes.WORKOUT_PLAYER}/$sessionId") },
                onViewAllPrograms = { navController.navigate(NavRoutes.PROGRAMS) },
                onViewProgress = { navController.navigate(NavRoutes.PROGRESS) },
                onProfileClick = { navController.navigate(NavRoutes.PROFILE) }
            )
        }

        composable(NavRoutes.PROGRAMS) {
            ProgramsScreen(
                onProgramClick = { id -> navController.navigate("${NavRoutes.PROGRAM_DETAIL}/$id") },
                onWorkoutClick = { id -> navController.navigate("${NavRoutes.WORKOUT_DETAIL}/$id") }
            )
        }

        composable(
            route = "${NavRoutes.PROGRAM_DETAIL}/{programId}",
            arguments = listOf(navArgument("programId") { type = NavType.StringType })
        ) { backStackEntry ->
            val programId = backStackEntry.getString()!!
            ProgramDetailScreen(
                programId = programId,
                onStartProgram = { workoutId -> navController.navigate("${NavRoutes.WORKOUT_DETAIL}/$workoutId") },
                onWorkoutClick = { id -> navController.navigate("${NavRoutes.WORKOUT_DETAIL}/$id") }
            )
        }

        composable(
            route = "${NavRoutes.WORKOUT_DETAIL}/{workoutId}",
            arguments = listOf(navArgument("workoutId") { type = NavType.StringType })
        ) { backStackEntry ->
            val workoutId = backStackEntry.getString()!!
            WorkoutDetailScreen(
                workoutId = workoutId,
                onStartWorkout = { sessionId -> navController.navigate("${NavRoutes.WORKOUT_PLAYER}/$sessionId") }
            )
        }

        composable(
            route = "${NavRoutes.WORKOUT_PLAYER}/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.getString()!!
            WorkoutPlayerScreen(sessionId = sessionId)
        }

        composable(NavRoutes.EXERCISE_LIBRARY) {
            ExerciseLibraryScreen(
                onExerciseClick = { id -> navController.navigate("${NavRoutes.EXERCISE_DETAIL}/$id") }
            )
        }

        composable(
            route = "${NavRoutes.EXERCISE_DETAIL}/{exerciseId}",
            arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val exerciseId = backStackEntry.getString()!!
            ExerciseDetailScreen(exerciseId = exerciseId)
        }

        composable(NavRoutes.PROGRESS) {
            ProgressScreen()
        }

        composable(NavRoutes.CUSTOM_WORKOUT) {
            CustomWorkoutBuilderScreen(
                onSave = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.PROFILE) {
            ProfileScreen(
                onSettingsClick = { navController.navigate(NavRoutes.SETTINGS) }
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen()
        }
    }
}

object NavRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val PROGRAMS = "programs"
    const val PROGRAM_DETAIL = "program_detail"
    const val WORKOUT_DETAIL = "workout_detail"
    const val WORKOUT_PLAYER = "workout_player"
    const val EXERCISE_LIBRARY = "exercise_library"
    const val EXERCISE_DETAIL = "exercise_detail"
    const val PROGRESS = "progress"
    const val CUSTOM_WORKOUT = "custom_workout"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
}