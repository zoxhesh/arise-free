package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Exercise
import com.arisefree.data.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun loadExercise(exerciseId: String) {
        viewModelScope.launch {
            exerciseRepository.getById(exerciseId).collect { exercise ->
                _uiState.value = ExerciseDetailUiState(
                    exercise = exercise,
                    isLoading = exercise == null
                )
            }
        }
    }
}

data class ExerciseDetailUiState(
    val exercise: Exercise? = null,
    val isLoading: Boolean = true
)