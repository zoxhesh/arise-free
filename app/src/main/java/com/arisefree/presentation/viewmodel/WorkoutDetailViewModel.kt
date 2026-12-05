package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Workout
import com.arisefree.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutDetailViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun loadWorkout(workoutId: String) {
        viewModelScope.launch {
            workoutRepository.getById(workoutId).collect { workout ->
                _uiState.value = WorkoutDetailUiState(
                    workout = workout,
                    isLoading = workout == null
                )
            }
        }
    }
}

data class WorkoutDetailUiState(
    val workout: Workout? = null,
    val isLoading: Boolean = true
)