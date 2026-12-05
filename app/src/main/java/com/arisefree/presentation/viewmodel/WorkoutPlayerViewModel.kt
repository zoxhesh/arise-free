package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.SetLog
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutExercise
import com.arisefree.data.model.WorkoutSession
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.data.repository.SessionRepository
import com.arisefree.data.repository.TrackingRepository
import com.arisefree.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class WorkoutPlayerViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val trackingRepository: TrackingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutPlayerUiState())
    val uiState = _uiState.asStateFlow()

    private var workout: Workout? = null
    private var session: WorkoutSession? = null
    private var startTime = System.currentTimeMillis()
    private var workoutTimerJob: kotlinx.coroutines.Job? = null
    private var restTimerJob: kotlinx.coroutines.Job? = null

    fun loadSession(sessionId: String) {
        viewModelScope.launch {
            sessionRepository.getById(sessionId).collect { session ->
                this@WorkoutPlayerViewModel.session = session
                if (session != null) {
                    loadWorkout(session.workoutId!!)
                }
            }
        }
    }

    private fun loadWorkout(workoutId: String) {
        viewModelScope.launch {
            workoutRepository.getById(workoutId).collect { workout ->
                this@WorkoutPlayerViewModel.workout = workout
                if (workout != null) {
                    initializeSession(workout)
                    startWorkoutTimer()
                }
            }
        }
    }

    private fun initializeSession(workout: Workout) {
        val exercises = workout.exercises.map { we ->
            we.copy(
                sets = we.sets,
                targetReps = we.targetReps,
                targetWeight = we.targetWeight,
                restTimeSeconds = we.restTimeSeconds
            )
        }

        val initialSets = exercises.flatMap { exercise ->
            (1..exercise.sets).map { setNum ->
                SetLog(
                    sessionId = session?.id ?: "",
                    exerciseId = exercise.exerciseId,
                    exerciseName = exercise.exerciseName,
                    setNumber = setNum,
                    targetWeight = exercise.targetWeight,
                    targetReps = exercise.targetReps,
                    restTimeSeconds = exercise.restTimeSeconds,
                    isCompleted = false
                )
            }
        }

        _uiState.value = WorkoutPlayerUiState(
            workout = workout,
            session = session,
            currentExerciseIndex = 0,
            totalExercises = exercises.size,
            currentExercise = exercises.firstOrNull(),
            currentExerciseSets = initialSets.filter { it.exerciseId == exercises.firstOrNull()?.exerciseId },
            workoutElapsedSeconds = 0,
            progressPercent = 0f,
            isLoading = false
        )
    }

    private fun startWorkoutTimer() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { state ->
                    val elapsed = (System.currentTimeMillis() - startTime) / 1000
                    val progress = if (state.totalExercises > 0) {
                        (state.currentExerciseIndex.toFloat() / state.totalExercises * 100).coerceIn(0f, 100f)
                    } else 0f
                    state.copy(
                        workoutElapsedSeconds = elapsed.toInt(),
                        progressPercent = progress
                    )
                }
            }
        }
    }

    fun completeSet(setIndex: Int, weight: Double, reps: Int, rpe: Double) {
        _uiState.update { state ->
            val updatedSets = state.currentExerciseSets.toMutableList()
            if (setIndex < updatedSets.size) {
                val updatedSet = updatedSets[setIndex].copy(
                    weight = weight,
                    reps = reps,
                    rpe = rpe,
                    isCompleted = true,
                    timestamp = System.currentTimeMillis()
                )
                updatedSets[setIndex] = updatedSet

                // Save to database
                viewModelScope.launch {
                    trackingRepository.insertSetLog(updatedSet)
                }
            }

            // Calculate progress
            val totalSets = state.workout?.exercises?.sumOf { it.sets } ?: 1
            val completedSets = state.currentExerciseSets.count { it.isCompleted } +
                state.workout?.exercises?.take(state.currentExerciseIndex)?.sumOf { it.sets } ?: 0
            val progress = if (totalSets > 0) (completedSets.toFloat() / totalSets * 100).coerceIn(0f, 100f) else 0f

            state.copy(
                currentExerciseSets = updatedSets,
                progressPercent = progress
            )
        } else state
        }
    }

    fun nextExercise() {
        _uiState.update { state ->
            val nextIndex = (state.currentExerciseIndex + 1).coerceAtMost(state.totalExercises - 1)
            val nextExercise = state.workout?.exercises?.getOrNull(nextIndex)
            val nextSets = nextExercise?.let { ex ->
                (1..ex.sets).map { setNum ->
                    SetLog(
                        sessionId = state.session?.id ?: "",
                        exerciseId = ex.exerciseId,
                        exerciseName = ex.exerciseName,
                        setNumber = setNum,
                        targetWeight = ex.targetWeight,
                        targetReps = ex.targetReps,
                        restTimeSeconds = ex.restTimeSeconds,
                        isCompleted = false
                    )
                }
            } ?: emptyList()

            state.copy(
                currentExerciseIndex = nextIndex,
                currentExercise = nextExercise,
                currentExerciseSets = nextSets
            )
        }
    }

    fun previousExercise() {
        _uiState.update { state ->
            val prevIndex = (state.currentExerciseIndex - 1).coerceAtLeast(0)
            val prevExercise = state.workout?.exercises?.getOrNull(prevIndex)
            val prevSets = prevExercise?.let { ex ->
                (1..ex.sets).map { setNum ->
                    SetLog(
                        sessionId = state.session?.id ?: "",
                        exerciseId = ex.exerciseId,
                        exerciseName = ex.exerciseName,
                        setNumber = setNum,
                        targetWeight = ex.targetWeight,
                        targetReps = ex.targetReps,
                        restTimeSeconds = ex.restTimeSeconds,
                        isCompleted = false
                    )
                }
            } ?: emptyList()

            state.copy(
                currentExerciseIndex = prevIndex,
                currentExercise = prevExercise,
                currentExerciseSets = prevSets
            )
        }
    }

    fun goToExercise(index: Int) {
        _uiState.update { state ->
            val exercise = state.workout?.exercises?.getOrNull(index)
            val sets = exercise?.let { ex ->
                (1..ex.sets).map { setNum ->
                    SetLog(
                        sessionId = state.session?.id ?: "",
                        exerciseId = ex.exerciseId,
                        exerciseName = ex.exerciseName,
                        setNumber = setNum,
                        targetWeight = ex.targetWeight,
                        targetReps = ex.targetReps,
                        restTimeSeconds = ex.restTimeSeconds,
                        isCompleted = false
                    )
                }
            } ?: emptyList()

            state.copy(
                currentExerciseIndex = index,
                currentExercise = exercise,
                currentExerciseSets = sets
            )
        }
    }

    fun startRestTimer(restTimeSeconds: Int) {
        _uiState.update { state ->
            state.copy(
                showRestTimer = true,
                restTimerActive = true,
                restTimeRemaining = restTimeSeconds
            )
        }

        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            var remaining = restTimeSeconds
            while (remaining > 0) {
                delay(1000)
                remaining--
                _uiState.update { it.copy(restTimeRemaining = remaining) }
            }
        }
    }

    fun onRestTimerComplete() {
        restTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                showRestTimer = false,
                restTimerActive = false,
                restTimeRemaining = 0
            )
        }
    }

    fun skipRest() {
        restTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                showRestTimer = false,
                restTimerActive = false,
                restTimeRemaining = 0
            )
        }
    }

    fun cancelRest() {
        restTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                showRestTimer = false,
                restTimerActive = false,
                restTimeRemaining = 0
            )
        }
    }

    fun showExitDialog() {
        // TODO: Show exit confirmation dialog
    }

    fun showFinishDialog() {
        // TODO: Show finish workout dialog
        finishWorkout()
    }

    fun finishWorkout() {
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()

        viewModelScope.launch {
            val endTime = System.currentTimeMillis()
            val duration = (endTime - startTime) / 1000

            // Calculate totals
            val allSets = _uiState.value.workout?.exercises?.flatMap { exercise ->
                _uiState.value.currentExerciseSets // This is simplified - would need all sets
            } ?: emptyList()

            val completedSets = allSets.filter { it.isCompleted }
            val totalVolume = completedSets.sumOf { it.weight * it.reps }
            val totalReps = completedSets.sumOf { it.reps }

            val completedSession = session?.copy(
                endTime = endTime,
                durationSeconds = duration.toInt(),
                isCompleted = true,
                totalVolume = totalVolume,
                totalSets = completedSets.size,
                totalReps = totalReps
            )

            completedSession?.let {
                sessionRepository.update(it)
            }
        }

        // Navigate back
        // navController.popBackStack()
    }

    override fun onCleared() {
        super.onCleared()
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()
    }
}

data class WorkoutPlayerUiState(
    val workout: Workout? = null,
    val session: WorkoutSession? = null,
    val currentExerciseIndex: Int = 0,
    val totalExercises: Int = 0,
    val currentExercise: WorkoutExercise? = null,
    val currentExerciseSets: List<SetLog> = emptyList(),
    val workoutElapsedSeconds: Int = 0,
    val progressPercent: Float = 0f,
    val showRestTimer: Boolean = false,
    val restTimerActive: Boolean = false,
    val restTimeRemaining: Int = 0,
    val isLoading: Boolean = true
)