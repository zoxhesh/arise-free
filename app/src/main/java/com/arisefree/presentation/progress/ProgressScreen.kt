package com.arisefree.presentation.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.CalendarMonth
import androidx.compose.material3.icons.filled.Download
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.LineWeight
import androidx.compose.material3.icons.filled.Person
import androidx.compose.material3.icons.filled.ShowChart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.arisefree.data.model.BodyMeasurement
import com.arisefree.data.model.ProgressPhoto
import com.arisefree.data.repository.TrackingRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.ProgressViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun ProgressScreen() {
    val viewModel: ProgressViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Progress", style = Typography.titleLarge) },
            actions = {
                IconButton(onClick = { /* Export data */ }) {
                    Icon(Icons.Default.Download, contentDescription = "Export")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
        )

        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize()
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Body Measurements
                    item { BodyMeasurementsSection(
                        measurements = uiState.measurements,
                        latestMeasurement = uiState.latestMeasurement,
                        weightHistory = uiState.weightHistory,
                        bodyFatHistory = uiState.bodyFatHistory,
                        onAddMeasurement = { /* Nav to add measurement */ }
                    ) }

                    // Progress Photos
                    item { ProgressPhotosSection(
                        photos = uiState.photos,
                        onAddPhoto = { /* Nav to add photo */ }
                    ) }

                    // Strength Charts
                    item { StrengthChartsSection(
                        volumeData = uiState.volumeData,
                        prData = uiState.prData
                    ) }

                    // Workout Stats
                    item { WorkoutStatsSection(stats = uiState.stats) }
                }
            }
        }
    }
}

@Composable
fun BodyMeasurementsSection(
    measurements: List<BodyMeasurement>,
    latestMeasurement: BodyMeasurement?,
    weightHistory: List<Double>,
    bodyFatHistory: List<Double>,
    onAddMeasurement: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Body Measurements", style = Typography.titleMedium)
                Button(onClick = onAddMeasurement) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Text("Add")
                }
            }

            latestMeasurement?.let { measurement ->
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MeasurementStat(label = "Weight", value = "${measurement.weight} kg", icon = Icons.Default.LineWeight)
                    MeasurementStat(label = "Body Fat", value = "${measurement.bodyFatPercentage}%", icon = Icons.Default.Person)
                    MeasurementStat(label = "BMI", value = String.format("%.1f", measurement.bmi), icon = Icons.Default.ShowChart)
                }
            }

            // Weight Chart Placeholder
            if (weightHistory.size > 1) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(colorScheme.surfaceVariant)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Weight Trend Chart (Vico)", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                }
            }

            // Body Fat Chart Placeholder
            if (bodyFatHistory.size > 1) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(colorScheme.surfaceVariant)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Body Fat Trend Chart (Vico)", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun MeasurementStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text(label, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProgressPhotosSection(
    photos: List<ProgressPhoto>,
    onAddPhoto: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Progress Photos", style = Typography.titleMedium)
                Button(onClick = onAddPhoto) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Text("Add")
                }
            }

            if (photos.isEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(colorScheme.surfaceVariant)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Photos", tint = colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No progress photos yet", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)
                ) {
                    items(photos.take(6)) { photo ->
                        PhotoCard(photo = photo)
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoCard(photo: ProgressPhoto) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.size(100.dp, 130.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(colorScheme.surfaceVariant)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Image, contentDescription = "Photo", tint = colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(32.dp))
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(photo.tags.joinToString(", "), style = Typography.labelSmall, color = colorScheme.onSurfaceVariant)
                Text(android.text.format.DateFormat.format("MMM dd", photo.date), style = Typography.labelSmall, color = colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun StrengthChartsSection(
    volumeData: List<Pair<String, Double>>,
    prData: List<Pair<String, Double>>
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Strength Progress", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            // Volume Chart
            Text("Volume Over Time", style = Typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(colorScheme.surfaceVariant)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Volume Chart (Vico)", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PR Chart
            Text("Personal Records", style = Typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(colorScheme.surfaceVariant)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("PR Chart (Vico)", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun WorkoutStatsSection(stats: ProgressStats) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Workout Statistics", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatItem(label = "Total Workouts", value = stats.totalWorkouts.toString(), icon = Icons.Default.FitnessCenter)
                StatItem(label = "Total Hours", value = String.format("%.1f", stats.totalHours), icon = Icons.Default.Timer)
                StatItem(label = "Total Volume", value = formatVolume(stats.totalVolume), icon = Icons.Default.LineWeight)
                StatItem(label = "Current Streak", value = "${stats.currentStreak} days", icon = Icons.Default.LocalFireDepartment)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text(label, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
    }
}

fun formatVolume(volume: Double): String {
    return if (volume >= 1000) "${(volume / 1000).toString().take(4)}k" else volume.toInt().toString()
}

data class ProgressStats(
    val totalWorkouts: Int = 0,
    val totalHours: Double = 0.0,
    val totalVolume: Double = 0.0,
    val currentStreak: Int = 0
)