package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.Achievement
import com.arisefree.data.model.UserProfile
import com.arisefree.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val profile = profileRepository.getProfile("default")
            val achievements = profileRepository.getAllAchievements()

            combine(profile, achievements) { profile, achievements ->
                val stats = calculateStats(profile, achievements)
                ProfileUiState(
                    profile = profile,
                    achievements = achievements,
                    stats = stats,
                    isLoading = profile == null
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun calculateStats(profile: UserProfile?, achievements: List<Achievement>): ProfileStats {
        // This would come from session repository in a real implementation
        return ProfileStats(
            totalWorkouts = 0,
            totalHours = 0.0,
            totalVolume = 0.0,
            currentStreak = 0
        )
    }
}

data class ProfileUiState(
    val profile: UserProfile? = null,
    val achievements: List<Achievement> = emptyList(),
    val stats: ProfileStats = ProfileStats(),
    val isLoading: Boolean = true
)

data class ProfileStats(
    val totalWorkouts: Int = 0,
    val totalHours: Double = 0.0,
    val totalVolume: Double = 0.0,
    val currentStreak: Int = 0
)