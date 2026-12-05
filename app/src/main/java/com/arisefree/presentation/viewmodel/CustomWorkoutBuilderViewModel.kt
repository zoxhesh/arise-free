package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Exercise
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutExercise
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomWorkoutBuilderViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _workoutName = MutableStateFlow("")
    val workoutName = _workoutName.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedExercises = MutableStateFlow<List<WorkoutExercise>>(emptyList())
    val selectedExercises = _selectedExercises.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Exercise>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _uiState = MutableStateFlow(CustomWorkoutBuilderUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeSearch()
        updateUiState()
    }

    private fun observeSearch() {
        viewModelScope.launch {
            combine(
                exerciseRepository.getAll(),
                searchQuery
            ) { exercises, query ->
                if (query.isBlank()) {
                    emptyList()
                } else {
                    exercises.filter { it.name.contains(query, ignoreCase = true) }.take(20)
                }
            }.collect { results ->
                _searchResults.value = results
            }
        }
    }

    private fun updateUiState() {
        viewModelScope.launch {
            combine(
                workoutName,
                selectedExercises,
                searchQuery,
                searchResults
            ) { name, selected, query, results ->
                CustomWorkoutBuilderUiState(
                    workoutName = name,
                    selectedExercises = selected,
                    searchQuery = query,
                    searchResults = results
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun setWorkoutName(name: String) {
        _workoutName.value = name
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addExercise(exercise: Exercise) {
        val newExercise = WorkoutExercise(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            sets = 3,
            targetReps = 10,
            targetWeight = 0.0,
            restTimeSeconds = 90,
            order = _selectedExercises.value.size
        )
        _selectedExercises.value = _selectedExercises.value + newExercise
    }

    fun removeExercise(index: Int) {
        val current = _selectedExercises.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _selectedExercises.value = current
        }
    }

    fun moveExercise(fromIndex: Int, toIndex: Int) {
        val current = _selectedExercises.value.toMutableList()
        if (fromIndex in current.indices && toIndex in current.indices) {
            val item = current.removeAt(fromIndex)
            current.add(toIndex, item)
            // Update order
            current.forEachIndexed { idx, ex ->
                current[idx] = ex.copy(order = idx)
            }
            _selectedExercises.value = current
        }
    }

    fun updateExerciseReps(index: Int, reps: Int) {
        val current = _selectedExercises.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(targetReps = reps)
            _selectedExercises.value = current
        }
    }

    fun updateExerciseSets(index: Int, sets: Int) {
        val current = _selectedExercises.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(sets = sets)
            _selectedExercises.value = current
        }
    }

    fun updateExerciseWeight(index: Int, weight: Double) {
        val current = _selectedExercises.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(targetWeight = weight)
            _selectedExercises.value = current
        }
    }

    fun updateExerciseRest(index: Int, rest: Int) {
        val current = _selectedExercises.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(restTimeSeconds = rest)
            _selectedExercises.value = current
        }
    }

    fun showSaveDialog() {
        // TODO: Show save dialog and save workout
        saveWorkout()
    }

    private fun saveWorkout() {
        viewModelScope.launch {
            val workout = Workout(
                id = "custom_${System.currentTimeMillis()}",
                name = _workoutName.value,
                description = "Custom workout",
                exercises = _selectedExercises.value,
                estimatedDurationMinutes = calculateDuration(),
                isCustom = true
            )
            workoutRepository.insert(workout)
        }
    }

    private fun calculateDuration(): Int {
        return _selectedExercises.value.sumOf { ex ->
            ex.sets * (ex.targetReps * 3 + ex.restTimeSeconds) / 60
        }.coerceAtLeast(5)
    }
}

data class CustomWorkoutBuilderUiState(
    val workoutName: String = "",
    val selectedExercises: List<WorkoutExercise> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<Exercise> = emptyList()
)