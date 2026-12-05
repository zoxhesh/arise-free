package com.arisefree.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.BodyMeasurement
import com.arisefree.data.model.ProgressPhoto
import com.arisefree.data.model.WorkoutSession
import com.arisefree.data.repository.TrackingRepository
import com.arisefree.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val measurements = trackingRepository.getAllMeasurements("default")
            val latestMeasurement = trackingRepository.getLatestMeasurement("default")
            val weightHistory = trackingRepository.getWeightHistory("default")
            val bodyFatHistory = trackingRepository.getBodyFatHistory("default")
            val photos = trackingRepository.getAllPhotos("default")
            val sessions = sessionRepository.getCompletedByUser("default")

            combine(measurements, latestMeasurement, weightHistory, bodyFatHistory, photos, sessions) { measurements, latest, weightHist, bodyFatHist, photos, sessions ->
                val stats = calculateStats(sessions)
                val volumeData = calculateVolumeData(sessions)
                val prData = calculatePRData()

                ProgressUiState(
                    measurements = measurements,
                    latestMeasurement = latest,
                    weightHistory = weightHist,
                    bodyFatHistory = bodyFatHist,
                    photos = photos,
                    stats = stats,
                    volumeData = volumeData,
                    prData = prData,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun calculateStats(sessions: List<WorkoutSession>): ProgressStats {
        val completed = sessions.filter { it.isCompleted }
        val totalDuration = completed.sumOf { it.durationSeconds }
        val totalVolume = completed.sumOf { it.totalVolume }
        val streak = calculateStreak(completed)

        return ProgressStats(
            totalWorkouts = completed.size,
            totalHours = totalDuration / 3600.0,
            totalVolume = totalVolume,
            currentStreak = streak
        )
    }

    private fun calculateStreak(sessions: List<WorkoutSession>): Int {
        if (sessions.isEmpty()) return 0
        var streak = 0
        var currentDate = java.time.LocalDate.now()
        val sessionDates = sessions.map { it.startTime }.distinct().sortedDescending()

        for (timestamp in sessionDates) {
            val sessionDate = java.time.Instant.ofEpochMilli(timestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            if (sessionDate == currentDate || sessionDate == currentDate.minusDays(streak)) {
                streak++
                currentDate = sessionDate
            } else {
                break
            }
        }
        return streak
    }

    private fun calculateVolumeData(sessions: List<WorkoutSession>): List<Pair<String, Double>> {
        // Group by week
        val weeklyVolume = sessions.filter { it.isCompleted }
            .groupBy { getWeekKey(it.startTime) }
            .mapValues { (_, sessions) -> sessions.sumOf { it.totalVolume } }
            .toList()
            .sortedBy { it.first }
            .map { (week, volume) -> week to volume }
        return weeklyVolume
    }

    private fun calculatePRData(): List<Pair<String, Double>> {
        // Return empty for now - would need exercise-specific PR data
        return emptyList()
    }

    private fun getWeekKey(timestamp: Long): String {
        val date = java.time.Instant.ofEpochMilli(timestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val weekStart = date.minusDays(date.dayOfWeek.value - 1)
        return weekStart.toString()
    }
}

data class ProgressUiState(
    val measurements: List<BodyMeasurement> = emptyList(),
    val latestMeasurement: BodyMeasurement? = null,
    val weightHistory: List<Double> = emptyList(),
    val bodyFatHistory: List<Double> = emptyList(),
    val photos: List<ProgressPhoto> = emptyList(),
    val stats: ProgressStats = ProgressStats(),
    val volumeData: List<Pair<String, Double>> = emptyList(),
    val prData: List<Pair<String, Double>> = emptyList(),
    val isLoading: Boolean = true
)

data class ProgressStats(
    val totalWorkouts: Int = 0,
    val totalHours: Double = 0.0,
    val totalVolume: Double = 0.0,
    val currentStreak: Int = 0
)