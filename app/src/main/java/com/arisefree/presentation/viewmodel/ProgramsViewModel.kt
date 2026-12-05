package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Program
import com.arisefree.data.model.ProgramCategory
import com.arisefree.data.model.Difficulty
import com.arisefree.data.repository.ProgramRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgramsViewModel @Inject constructor(
    private val programRepository: ProgramRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ProgramCategory?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    val selectedDifficulty = _selectedDifficulty.asStateFlow()

    private val _uiState = MutableStateFlow(ProgramsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observePrograms()
    }

    private fun observePrograms() {
        viewModelScope.launch {
            val programsFlow = programRepository.getAllBuiltIn()

            combine(
                programsFlow,
                searchQuery,
                selectedCategory,
                selectedDifficulty
            ) { programs, query, category, difficulty ->
                var filtered = programs

                if (query.isNotBlank()) {
                    filtered = filtered.filter { it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
                }

                if (category != null) {
                    filtered = filtered.filter { it.category == category }
                }

                if (difficulty != null) {
                    filtered = filtered.filter { it.difficulty == difficulty }
                }

                ProgramsUiState(
                    allPrograms = programs,
                    filteredPrograms = filtered,
                    searchQuery = query,
                    selectedCategory = category,
                    selectedDifficulty = difficulty,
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

    fun setCategory(category: ProgramCategory?) {
        _selectedCategory.value = category
    }

    fun setDifficulty(difficulty: Difficulty?) {
        _selectedDifficulty.value = difficulty
    }
}

data class ProgramsUiState(
    val allPrograms: List<Program> = emptyList(),
    val filteredPrograms: List<Program> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ProgramCategory? = null,
    val selectedDifficulty: Difficulty? = null,
    val isLoading: Boolean = true
)