package com.arisefree.presentation.workout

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
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.CalendarMonth
import androidx.compose.material3.icons.filled.Event
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Whatshot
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
import androidx.navigation.NavController
import androidx.navigation.compose.navController
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutExercise
import com.arisefree.data.repository.WorkoutRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.WorkoutDetailViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Composable
fun WorkoutDetailScreen(
    workoutId: String,
    onStartWorkout: (String) -> Unit
) {
    val viewModel: WorkoutDetailViewModel = hiltViewModel()
    val navController = navController()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("", style = Typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                uiState.workout?.let { workout ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header
                        item { WorkoutHeader(workout = workout) }

                        // Stats
                        item { WorkoutStats(workout = workout) }

                        // Exercises
                        if (workout.exercises.isNotEmpty()) {
                            item { SectionHeader(title = "Exercises (${workout.exercises.size})") }
                            itemsIndexed(workout.exercises) { index, exercise ->
                                WorkoutExerciseItem(
                                    exercise = exercise,
                                    exerciseNumber = index + 1,
                                    onClick = { /* Nav to exercise detail */ }
                                )
                            }
                        }

                        // Notes
                        if (workout.description.isNotBlank()) {
                            item { WorkoutNotes(workout = workout) }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar
        uiState.workout?.let { workout ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Button(
                    onClick = { onStartWorkout(workout.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Workout", style = Typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun WorkoutHeader(workout: Workout) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(colorScheme.surfaceVariant)
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.FitnessCenter, contentDescription = workout.name, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(workout.name, style = Typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        if (workout.description.isNotBlank()) {
            Text(workout.description, style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun WorkoutStats(workout: Workout) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    val totalSets = workout.exercises.sumOf { it.sets }
    val totalReps = workout.exercises.sumOf { it.sets * it.targetReps }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatItem(
                icon = Icons.Default.Timer,
                label = "Duration",
                value = "${workout.estimatedDurationMinutes} min"
            )
            StatItem(
                icon = Icons.Default.FitnessCenter,
                label = "Exercises",
                value = "${workout.exercises.size}"
            )
            StatItem(
                icon = Icons.Default.FormatListNumbered,
                label = "Sets",
                value = totalSets.toString()
            )
            StatItem(
                icon = Icons.Default.Repeat,
                label = "Reps",
                value = totalReps.toString()
            )
        }
    }
}

@Composable
fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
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
fun WorkoutExerciseItem(
    exercise: WorkoutExercise,
    exerciseNumber: Int,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exercise number
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colorScheme.primaryContainer)
                    .clip(RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(exerciseNumber.toString(), style = Typography.titleMedium.copy(color = colorScheme.primary, fontWeight = FontWeight.Bold))
            }
            Spacer(modifier = Modifier.width(16.dp))

            // Exercise info
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.exerciseName, style = Typography.titleMedium)
                if (exercise.notes.isNotBlank()) {
                    Text(exercise.notes, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("${exercise.sets} × ${exercise.targetReps}", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    if (exercise.targetWeight > 0) {
                        Text("${exercise.targetWeight} kg", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    }
                    Text("${exercise.restTimeSeconds}s rest", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                }
            }

            if (exercise.isSuperset) {
                androidx.compose.material3.Chip(
                    onClick = {},
                    label = { Text("Superset ${exercise.supersetGroup}") },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = colorScheme.tertiaryContainer,
                        contentColor = colorScheme.onTertiaryContainer
                    )
                )
            }
        }
    }
}

@Composable
fun WorkoutNotes(workout: Workout) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Notes", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(workout.description, style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(title, style = Typography.titleMedium, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
}