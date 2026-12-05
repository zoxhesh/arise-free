package com.arisefree.presentation.programs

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
import com.arisefree.data.model.Program
import com.arisefree.data.model.Workout
import com.arisefree.data.repository.ProgramRepository
import com.arisefree.data.repository.WorkoutRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.ProgramDetailViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Composable
fun ProgramDetailScreen(
    programId: String,
    onStartProgram: (String) -> Unit,
    onWorkoutClick: (String) -> Unit
) {
    val viewModel: ProgramDetailViewModel = hiltViewModel()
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
                uiState.program?.let { program ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header
                        item { ProgramHeader(program = program) }

                        // Stats
                        item { ProgramStats(program = program) }

                        // Workouts
                        if (uiState.workouts.isNotEmpty()) {
                            item { SectionHeader(title = "Workouts (${uiState.workouts.size})") }
                            items(uiState.workouts) { workout ->
                                ProgramWorkoutItem(
                                    workout = workout,
                                    onClick = { onWorkoutClick(workout.id) }
                                )
                            }
                        }

                        // About
                        item { ProgramAbout(program = program) }

                        // Equipment
                        if (program.requiredEquipment.isNotEmpty()) {
                            item { ProgramEquipment(program = program) }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar
        uiState.program?.let { program ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Button(
                    onClick = { onStartProgram(program.workouts.firstOrNull() ?: "") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = program.workouts.isNotEmpty()
                ) {
                    Text("Start Program", style = Typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ProgramHeader(program: Program) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Thumbnail
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(colorScheme.surfaceVariant)
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.FitnessCenter, contentDescription = program.name, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(program.name, style = Typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(program.description, style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun ProgramStats(program: Program) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatItem(
                icon = Icons.Default.CalendarMonth,
                label = "Duration",
                value = "${program.durationWeeks} weeks"
            )
            StatItem(
                icon = Icons.Default.Event,
                label = "Frequency",
                value = "${program.daysPerWeek} days/week"
            )
            StatItem(
                icon = Icons.Default.Whatshot,
                label = "Difficulty",
                value = program.difficulty.displayName
            )
            StatItem(
                icon = Icons.Default.FitnessCenter,
                label = "Workouts",
                value = "${program.workouts.size}"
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
fun ProgramWorkoutItem(
    workout: Workout,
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
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(colorScheme.primaryContainer)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = workout.name, tint = colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.name, style = Typography.titleMedium)
                Text("${workout.exercises.size} exercises • ${workout.estimatedDurationMinutes} min", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ArrowForward, contentDescription = "View", tint = colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ProgramAbout(program: Program) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("About this Program", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(program.description, style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)

            if (program.targetGoals.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Targets", style = Typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(program.targetGoals) { goal ->
                        androidx.compose.material3.Chip(
                            onClick = {},
                            label = { Text(goal.displayName) },
                            colors = androidx.compose.material3.ChipDefaults.colors(
                                containerColor = colorScheme.secondaryContainer,
                                contentColor = colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgramEquipment(program: Program) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Equipment Needed", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(program.requiredEquipment) { equipment ->
                    androidx.compose.material3.Chip(
                        onClick = {},
                        label = { Text(equipment.displayName) },
                        leadingIcon = { Icon(getEquipmentIcon(equipment), contentDescription = equipment.displayName, modifier = Modifier.size(18.dp)) },
                        colors = androidx.compose.material3.ChipDefaults.colors(
                            containerColor = colorScheme.surfaceVariant,
                            contentColor = colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun getEquipmentIcon(equipment: com.arisefree.data.model.Equipment): androidx.compose.ui.graphics.vector.ImageVector {
    return when (equipment) {
        com.arisefree.data.model.Equipment.BODYWEIGHT -> Icons.Default.Accessibility
        com.arisefree.data.model.Equipment.DUMBBELLS -> Icons.Default.FitnessCenter
        com.arisefree.data.model.Equipment.BARBELL -> Icons.Default.FitnessCenter
        com.arisefree.data.model.Equipment.KETTLEBELL -> Icons.Default.FitnessCenter
        com.arisefree.data.model.Equipment.RESISTANCE_BANDS -> Icons.Default.Expand
        com.arisefree.data.model.Equipment.CABLE_MACHINE -> Icons.Default.Settings
        com.arisefree.data.model.Equipment.SMITH_MACHINE -> Icons.Default.Settings
        com.arisefree.data.model.Equipment.PULL_UP_BAR -> Icons.Default.FitnessCenter
        com.arisefree.data.model.Equipment.DIP_STATION -> Icons.Default.FitnessCenter
        com.arisefree.data.model.Equipment.BENCH -> Icons.Default.Weekend
        com.arisefree.data.model.Equipment.INCLINE_BENCH -> Icons.Default.Weekend
        com.arisefree.data.model.Equipment.DECLINE_BENCH -> Icons.Default.Weekend
        com.arisefree.data.model.Equipment.LEG_PRESS -> Icons.Default.DirectionsRun
        com.arisefree.data.model.Equipment.LEG_EXTENSION -> Icons.Default.DirectionsRun
        com.arisefree.data.model.Equipment.LEG_CURL -> Icons.Default.DirectionsRun
        com.arisefree.data.model.Equipment.CARDIO_MACHINE -> Icons.Default.DirectionsRun
        com.arisefree.data.model.Equipment.YOGA_MAT -> Icons.Default.SelfImprovement
        com.arisefree.data.model.Equipment.FOAM_ROLLER -> Icons.Default.SportsGymnastics
        else -> Icons.Default.Construction
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(title, style = Typography.titleMedium, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
}