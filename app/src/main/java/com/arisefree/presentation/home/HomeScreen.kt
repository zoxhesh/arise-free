package com.arisefree.presentation.home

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
import androidx.compose.material3.icons.filled.ArrowForward
import androidx.compose.material3.icons.filled.CalendarMonth
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Person
import androidx.compose.material3.icons.filled.Settings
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
import com.arisefree.data.model.FitnessGoal
import com.arisefree.data.model.Program
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutSession
import com.arisefree.data.repository.ProfileRepository
import com.arisefree.data.repository.ProgramRepository
import com.arisefree.data.repository.SessionRepository
import com.arisefree.data.repository.WorkoutRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onProgramClick: (String) -> Unit,
    onWorkoutClick: (String) -> Unit,
    onContinueWorkout: (String) -> Unit,
    onViewAllPrograms: () -> Unit,
    onViewProgress: () -> Unit,
    onProfileClick: () -> Unit
) {
    val viewModel: HomeViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
        ) {
            // Top App Bar
            TopAppBar(
                title = { Text("Arise Free", style = Typography.titleLarge) },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
            )

            // Content
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 16.dp, 16.dp, 100.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Continue Workout
                    if (uiState.activeSession != null) {
                        item { ContinueWorkoutCard(session = uiState.activeSession!!, onClick = { onContinueWorkout(uiState.activeSession!!.id) }) }
                    }

                    // Today's Workout
                    if (uiState.todaysWorkout != null) {
                        item { TodaysWorkoutCard(workout = uiState.todaysWorkout!!, onClick = { onWorkoutClick(uiState.todaysWorkout!!.id) }) }
                    }

                    // Quick Stats
                    item { QuickStatsCard(stats = uiState.stats) }

                    // Recommended Programs
                    if (uiState.recommendedPrograms.isNotEmpty()) {
                        item { SectionHeader(title = "Recommended Programs", onSeeAll = onViewAllPrograms) }
                        item { ProgramsCarousel(programs = uiState.recommendedPrograms, onProgramClick = onProgramClick) }
                    }

                    // Quick Actions
                    item { QuickActionsCard(onViewProgress = onViewProgress) }
                }
            }
        }
    }
}

@Composable
fun ContinueWorkoutCard(
    session: WorkoutSession,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = colorScheme.primaryContainer,
            contentColor = colorScheme.onPrimaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(colorScheme.primary.copy(alpha = 0.2f))
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = "Workout", tint = colorScheme.primary, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Continue Workout", style = Typography.titleMedium)
                Text("${session.name} • ${session.completedExercises.size} exercises", style = Typography.bodySmall)
            }
            Icon(Icons.Default.ArrowForward, contentDescription = "Continue")
        }
    }
}

@Composable
fun TodaysWorkoutCard(
    workout: Workout,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Today's Workout", style = Typography.labelMedium, color = colorScheme.onSurfaceVariant)
                    Text(workout.name, style = Typography.titleLarge)
                }
                Text("${workout.exercises.size} exercises", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoChip(icon = Icons.Default.FitnessCenter, text = "${workout.estimatedDurationMinutes} min")
                InfoChip(icon = Icons.Default.Whatshot, text = workout.difficulty.displayName)
                InfoChip(icon = Icons.Default.LocalFireDepartment, text = "${workout.exercises.sumOf { it.sets * it.targetReps }} sets")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun QuickStatsCard(stats: HomeStats) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("This Week", style = Typography.titleMedium)
                Text("${stats.workoutsThisWeek} workouts", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatItem(label = "Workouts", value = stats.workoutsThisWeek.toString(), icon = Icons.Default.FitnessCenter)
                StatItem(label = "Minutes", value = stats.minutesThisWeek.toString(), icon = Icons.Default.Timer)
                StatItem(label = "Volume", value = formatVolume(stats.volumeThisWeek), icon = Icons.Default.Whatzhot)
                StatItem(label = "Calories", value = stats.caloriesThisWeek.toString(), icon = Icons.Default.LocalFireDepartment)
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

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = Typography.titleMedium)
        Text("See all", style = Typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.primary).let { text ->
            androidx.compose.material3.Text(text = text.text, style = text.style, color = text.color, onClick = onSeeAll)
        }
    }
}

@Composable
fun ProgramsCarousel(programs: List<Program>, onProgramClick: (String) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
    ) {
        items(programs) { program ->
            ProgramCard(program = program, onClick = { onProgramClick(program.id) })
        }
    }
}

@Composable
fun ProgramCard(program: Program, onClick: () -> Unit) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.size(160.dp, 200.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Thumbnail placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(colorScheme.surfaceVariant)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = program.name, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(32.dp))
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(program.name, style = Typography.titleSmall, maxLines = 2, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${program.durationWeeks} weeks", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    Text("•", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    Text("${program.daysPerWeek} days/week", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(program.difficulty.displayName, style = Typography.labelSmall, color = colorScheme.primary)
            }
        }
    }
}

@Composable
fun QuickActionsCard(onViewProgress: () -> Unit) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Quick Actions", style = Typography.titleMedium)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(icon = Icons.Default.ShowChart, label = "Progress", onClick = onViewProgress)
                ActionButton(icon = Icons.Default.FitnessCenter, label = "New Workout", onClick = {})
                ActionButton(icon = Icons.Default.CalendarMonth, label = "Calendar", onClick = {})
                ActionButton(icon = Icons.Default.Settings, label = "Settings", onClick = {})
            }
        }
    }
}

@Composable
fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.background(
                    modifier = Modifier.size(48.dp)
                        .background(colorScheme.primaryContainer)
                        .clip(RoundedCornerShape(12.dp)),
                    color = colorScheme.primaryContainer
                )
                Icon(icon, contentDescription = label, tint = colorScheme.primary, modifier = Modifier.size(24.dp))
            }
        }
        Text(label, style = Typography.labelSmall, textAlign = TextAlign.Center)
    }
}

@Composable
fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(colorScheme.surfaceVariant)
            .clip(RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp, end = 4.dp).size(16.dp))
        Text(text, style = Typography.labelSmall, color = colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
    }
}

fun formatVolume(volume: Double): String {
    return if (volume >= 1000) "${(volume / 1000).toString().take(4)}k" else volume.toInt().toString()
}

data class HomeStats(
    val workoutsThisWeek: Int = 0,
    val minutesThisWeek: Int = 0,
    val volumeThisWeek: Double = 0.0,
    val caloriesThisWeek: Int = 0
)