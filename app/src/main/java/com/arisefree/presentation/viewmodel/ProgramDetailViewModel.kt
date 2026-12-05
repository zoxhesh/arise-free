package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Program
import com.arisefree.data.model.Workout
import com.arisefree.data.repository.ProgramRepository
import com.arisefree.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgramDetailViewModel @Inject constructor(
    private val programRepository: ProgramRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgramDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun loadProgram(programId: String) {
        viewModelScope.launch {
            val programFlow = programRepository.getById(programId)
            val workoutsFlow = workoutRepository.getByProgramId(programId)

            combine(programFlow, workoutsFlow) { program, workouts ->
                ProgramDetailUiState(
                    program = program,
                    workouts = workouts,
                    isLoading = program == null
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}

data class ProgramDetailUiState(
    val program: Program? = null,
    val workouts: List<Workout> = emptyList(),
    val isLoading: Boolean = true
)