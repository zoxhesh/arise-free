package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.ActivityLevel
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.Equipment
import com.arisefree.data.model.FitnessGoal
import com.arisefree.data.model.FitnessLevel
import com.arisefree.data.model.Gender
import com.arisefree.data.model.UnitSystem
import com.arisefree.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _step = MutableStateFlow(0)
    val step = _step.asStateFlow()

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _gender = MutableStateFlow<Gender?>(null)
    val gender = _gender.asStateFlow()

    private val _dateOfBirth = MutableStateFlow<Long?>(null)
    val dateOfBirth = _dateOfBirth.asStateFlow()

    private val _height = MutableStateFlow<Double?>(null)
    val height = _height.asStateFlow()

    private val _weight = MutableStateFlow<Double?>(null)
    val weight = _weight.asStateFlow()

    private val _fitnessLevel = MutableStateFlow<FitnessLevel?>(null)
    val fitnessLevel = _fitnessLevel.asStateFlow()

    private val _primaryGoal = MutableStateFlow<FitnessGoal?>(null)
    val primaryGoal = _primaryGoal.asStateFlow()

    private val _secondaryGoals = MutableStateFlow<List<FitnessGoal>>(emptyList())
    val secondaryGoals = _secondaryGoals.asStateFlow()

    private val _activityLevel = MutableStateFlow<ActivityLevel?>(null)
    val activityLevel = _activityLevel.asStateFlow()

    private val _availableEquipment = MutableStateFlow<List<Equipment>>(emptyList())
    val availableEquipment = _availableEquipment.asStateFlow()

    private val _preferredUnits = MutableStateFlow<UnitSystem>(UnitSystem.METRIC)
    val preferredUnits = _preferredUnits.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun setStep(step: Int) {
        _step.value = step.coerceIn(0, 6)
    }

    fun nextStep() {
        _step.value = (_step.value + 1).coerceAtMost(6)
    }

    fun previousStep() {
        _step.value = (_step.value - 1).coerceAtLeast(0)
    }

    fun setName(name: String) { _name.value = name }
    fun setGender(gender: Gender) { _gender.value = gender }
    fun setDateOfBirth(timestamp: Long) { _dateOfBirth.value = timestamp }
    fun setHeight(height: Double) { _height.value = height }
    fun setWeight(weight: Double) { _weight.value = weight }
    fun setFitnessLevel(level: FitnessLevel) { _fitnessLevel.value = level }
    fun setPrimaryGoal(goal: FitnessGoal) { _primaryGoal.value = goal }
    fun toggleSecondaryGoal(goal: FitnessGoal) {
        val current = _secondaryGoals.value.toMutableList()
        if (current.contains(goal)) current.remove(goal) else current.add(goal)
        _secondaryGoals.value = current
    }
    fun setActivityLevel(level: ActivityLevel) { _activityLevel.value = level }
    fun toggleEquipment(equipment: Equipment) {
        val current = _availableEquipment.value.toMutableList()
        if (current.contains(equipment)) current.remove(equipment) else current.add(equipment)
        _availableEquipment.value = current
    }
    fun setPreferredUnits(units: UnitSystem) { _preferredUnits.value = units }

    fun validateCurrentStep(): Boolean {
        return when (_step.value) {
            0 -> _name.value.isNotBlank()
            1 -> _gender.value != null && _dateOfBirth.value != null
            2 -> _height.value != null && _weight.value != null
            3 -> _fitnessLevel.value != null
            4 -> _primaryGoal.value != null
            5 -> _activityLevel.value != null
            6 -> true
            else -> false
        }
    }

    fun completeOnboarding() {
        val profile = com.arisefree.data.model.UserProfile(
            userId = "default",
            name = _name.value,
            gender = _gender.value ?: Gender.NOT_SPECIFIED,
            dateOfBirth = _dateOfBirth.value ?: 0,
            height = _height.value ?: 0.0,
            weight = _weight.value ?: 0.0,
            fitnessLevel = _fitnessLevel.value ?: FitnessLevel.BEGINNER,
            primaryGoal = _primaryGoal.value ?: FitnessGoal.GENERAL_FITNESS,
            secondaryGoals = _secondaryGoals.value,
            activityLevel = _activityLevel.value ?: ActivityLevel.MODERATELY_ACTIVE,
            availableEquipment = _availableEquipment.value,
            preferredUnits = _preferredUnits.value
        )

        _isLoading.value = true
        viewModelScope.launch {
            try {
                profileRepository.insertProfile(profile)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
            }
        }
    }
}