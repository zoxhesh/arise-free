package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Program
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutSession
import com.arisefree.data.repository.ProfileRepository
import com.arisefree.data.repository.ProgramRepository
import com.arisefree.data.repository.SessionRepository
import com.arisefree.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val sessionRepository: SessionRepository,
    private val workoutRepository: WorkoutRepository,
    private val programRepository: ProgramRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val sessions = sessionRepository.getAllByUser("default")
            val workouts = workoutRepository.getAllBuiltIn()
            val programs = programRepository.getAllBuiltIn()
            val profile = profileRepository.getProfile("default")

            combine(sessions, workouts, programs, profile) { sessions, workouts, programs, profile ->
                val activeSession = sessions.find { !it.isCompleted }
                val todaysWorkout = getTodaysWorkout(programs, profile)
                val stats = calculateStats(sessions)

                HomeUiState(
                    activeSession = activeSession,
                    todaysWorkout = todaysWorkout,
                    recommendedPrograms = programs.take(5),
                    stats = stats
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun getTodaysWorkout(programs: List<Program>, profile: com.arisefree.data.model.UserProfile?): Workout? {
        // Find active program and get today's workout
        val activeProgram = programs.find { it.workouts.isNotEmpty() }
        return activeProgram?.workouts?.firstOrNull()?.let { id ->
            workoutRepository.getById(id).first()
        } ?: workoutRepository.getAllBuiltIn().first().firstOrNull()
    }

    private fun calculateStats(sessions: List<WorkoutSession>): HomeStats {
        val now = System.currentTimeMillis()
        val weekAgo = now - 7 * 24 * 60 * 60 * 1000
        val thisWeekSessions = sessions.filter { it.startTime >= weekAgo && it.isCompleted }

        return HomeStats(
            workoutsThisWeek = thisWeekSessions.size,
            minutesThisWeek = thisWeekSessions.sumOf { it.durationSeconds / 60 },
            volumeThisWeek = thisWeekSessions.sumOf { it.totalVolume },
            caloriesThisWeek = thisWeekSessions.sumOf { it.caloriesBurned }
        )
    }
}

data class HomeUiState(
    val activeSession: WorkoutSession? = null,
    val todaysWorkout: Workout? = null,
    val recommendedPrograms: List<Program> = emptyList(),
    val stats: HomeStats = HomeStats()
)