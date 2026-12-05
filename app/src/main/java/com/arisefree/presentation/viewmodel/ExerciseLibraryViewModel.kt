package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Exercise
import com.arisefree.data.model.MuscleGroup
import com.arisefree.data.model.Equipment
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.ExerciseType
import com.arisefree.data.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseLibraryViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscleGroup = _selectedMuscleGroup.asStateFlow()

    private val _selectedEquipment = MutableStateFlow<Equipment?>(null)
    val selectedEquipment = _selectedEquipment.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    val selectedDifficulty = _selectedDifficulty.asStateFlow()

    private val _selectedType = MutableStateFlow<ExerciseType?>(null)
    val selectedType = _selectedType.asStateFlow()

    private val _uiState = MutableStateFlow(ExerciseLibraryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeExercises()
    }

    private fun observeExercises() {
        viewModelScope.launch {
            val exercisesFlow = exerciseRepository.getAll()

            combine(
                exercisesFlow,
                searchQuery,
                selectedMuscleGroup,
                selectedEquipment,
                selectedDifficulty,
                selectedType
            ) { exercises, query, muscleGroup, equipment, difficulty, type ->
                var filtered = exercises

                if (query.isNotBlank()) {
                    filtered = filtered.filter { it.name.contains(query, ignoreCase = true) }
                }

                if (muscleGroup != null) {
                    filtered = filtered.filter { it.muscleGroup == muscleGroup || muscleGroup in it.secondaryMuscles }
                }

                if (equipment != null) {
                    filtered = filtered.filter { it.equipment == equipment }
                }

                if (difficulty != null) {
                    filtered = filtered.filter { it.difficulty == difficulty }
                }

                if (type != null) {
                    filtered = filtered.filter { it.exerciseType == type }
                }

                ExerciseLibraryUiState(
                    allExercises = exercises,
                    filteredExercises = filtered,
                    searchQuery = query,
                    selectedMuscleGroup = muscleGroup,
                    selectedEquipment = equipment,
                    selectedDifficulty = difficulty,
                    selectedType = type,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setMuscleGroup(muscleGroup: MuscleGroup?) {
        _selectedMuscleGroup.value = muscleGroup
    }

    fun setEquipment(equipment: Equipment?) {
        _selectedEquipment.value = equipment
    }

    fun setDifficulty(difficulty: Difficulty?) {
        _selectedDifficulty.value = difficulty
    }

    fun setType(type: ExerciseType?) {
        _selectedType.value = type
    }
}

data class ExerciseLibraryUiState(
    val allExercises: List<Exercise> = emptyList(),
    val filteredExercises: List<Exercise> = emptyList(),
    val searchQuery: String = "",
    val selectedMuscleGroup: MuscleGroup? = null,
    val selectedEquipment: Equipment? = null,
    val selectedDifficulty: Difficulty? = null,
    val selectedType: ExerciseType? = null,
    val isLoading: Boolean = true
)