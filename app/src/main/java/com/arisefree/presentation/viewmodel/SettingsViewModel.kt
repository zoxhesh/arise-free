package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.ThemePreference
import com.arisefree.data.model.UnitSystem
import com.arisefree.data.model.UserProfile
import com.arisefree.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            profileRepository.getProfile("default").collect { profile ->
                _uiState.value = SettingsUiState(profile = profile, isLoading = profile == null)
            }
        }
    }

    fun setUnits(units: UnitSystem) {
        viewModelScope.launch {
            val currentProfile = uiState.value.profile
            if (currentProfile != null) {
                val updated = currentProfile.copy(preferredUnits = units, updatedAt = System.currentTimeMillis())
                profileRepository.updateProfile(updated)
            }
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch {
            val currentProfile = uiState.value.profile
            if (currentProfile != null) {
                val updated = currentProfile.copy(theme = theme, updatedAt = System.currentTimeMillis())
                profileRepository.updateProfile(updated)
            }
        }
    }

    fun setWorkoutReminders(enabled: Boolean) {
        viewModelScope.launch {
            val currentProfile = uiState.value.profile
            if (currentProfile != null) {
                val updated = currentProfile.copy(workoutRemindersEnabled = enabled, updatedAt = System.currentTimeMillis())
                profileRepository.updateProfile(updated)
            }
        }
    }

    fun exportData() {
        // TODO: Implement data export
    }
}

data class SettingsUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = true
)