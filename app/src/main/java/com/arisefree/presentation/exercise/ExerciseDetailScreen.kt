package com.arisefree.presentation.exercise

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
import androidx.compose.material3.Chip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Keyboard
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
import com.arisefree.data.model.Exercise
import com.arisefree.data.model.MuscleGroup
import com.arisefree.data.model.Equipment
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.ExerciseDetailViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun ExerciseDetailScreen(exerciseId: String) {
    val viewModel: ExerciseDetailViewModel = hiltViewModel()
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
                uiState.exercise?.let { exercise ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header with video/image placeholder
                        item { ExerciseHeader(exercise = exercise) }

                        // Tags
                        item { ExerciseTags(exercise = exercise) }

                        // Instructions
                        if (exercise.instructions.isNotEmpty()) {
                            item { ExerciseInstructions(exercise = exercise) }
                        }

                        // Muscles worked
                        item { ExerciseMuscles(exercise = exercise) }

                        // Tips
                        if (exercise.tips.isNotEmpty()) {
                            item { ExerciseTips(exercise = exercise) }
                        }

                        // Alternatives
                        item { ExerciseAlternatives(exercise = exercise) }
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseHeader(exercise: Exercise) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Video/Image placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(colorScheme.surfaceVariant)
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = exercise.name, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                if (exercise.videoUrl.isNotBlank()) {
                    Button(
                        onClick = { /* Play video */ },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        )
                    ) {
                        Row {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                            Text("Watch Demo")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(exercise.name, style = Typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        if (exercise.description.isNotBlank()) {
            Text(exercise.description, style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun ExerciseTags(exercise: Exercise) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Primary muscle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Primary", style = Typography.labelMedium, color = colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(8.dp))
                Chip(
                    onClick = {},
                    label = { Text(exercise.muscleGroup.displayName) },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = getMuscleColor(exercise.muscleGroup).copy(alpha = 0.2f),
                        contentColor = getMuscleColor(exercise.muscleGroup)
                    )
                )
            }

            // Secondary muscles
            if (exercise.secondaryMuscles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Secondary", style = Typography.labelMedium, color = colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(exercise.secondaryMuscles) { muscle ->
                            Chip(
                                onClick = {},
                                label = { Text(muscle.displayName) },
                                colors = androidx.compose.material3.ChipDefaults.colors(
                                    containerColor = getMuscleColor(muscle).copy(alpha = 0.1f),
                                    contentColor = getMuscleColor(muscle)
                                )
                            )
                        }
                    }
                }
            }

            // Equipment & Difficulty & Type
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(
                    onClick = {},
                    label = { Text(exercise.equipment.displayName) },
                    leadingIcon = { Icon(getEquipmentIcon(exercise.equipment), contentDescription = exercise.equipment.displayName, modifier = Modifier.size(16.dp)) },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = colorScheme.onSurfaceVariant
                    )
                )
                Chip(
                    onClick = {},
                    label = { Text(exercise.difficulty.displayName) },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = getDifficultyColor(exercise.difficulty).copy(alpha = 0.2f),
                        contentColor = getDifficultyColor(exercise.difficulty)
                    )
                )
                Chip(
                    onClick = {},
                    label = { Text(exercise.exerciseType.displayName) },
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
fun ExerciseInstructions(exercise: Exercise) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Instructions", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                exercise.instructions.forEachIndexed { index, instruction ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(colorScheme.primaryContainer)
                                .clip(RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${index + 1}", style = Typography.labelMedium.copy(color = colorScheme.primary, fontWeight = FontWeight.Bold))
                        }
                        Text(instruction, style = Typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseMuscles(exercise: Exercise) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Muscles Worked", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            // Muscle diagram placeholder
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
                    Icon(Icons.Default.Accessibility, contentDescription = "Muscle diagram", tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Muscle diagram coming soon", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(
                    onClick = {},
                    label = { Text("Primary: ${exercise.muscleGroup.displayName}") },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = getMuscleColor(exercise.muscleGroup).copy(alpha = 0.2f),
                        contentColor = getMuscleColor(exercise.muscleGroup)
                    )
                )
                if (exercise.secondaryMuscles.isNotEmpty()) {
                    Chip(
                        onClick = {},
                        label = { Text("Secondary: ${exercise.secondaryMuscles.joinToString(", ") { it.displayName }}") },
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
fun ExerciseTips(exercise: Exercise) {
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tips", style = Typography.titleMedium)
                Icon(Icons.Default.Lightbulb, contentDescription = "Tips", tint = colorScheme.tertiary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercise.tips.forEach { tip ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Tip", tint = colorScheme.tertiary, modifier = Modifier.padding(top = 4.dp).size(20.dp))
                        Text(tip, style = Typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseAlternatives(exercise: Exercise) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Alternatives", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Similar exercises targeting ${exercise.muscleGroup.displayName.toLowerCase()}", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Alternatives feature coming soon", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun getMuscleColor(muscleGroup: MuscleGroup): Color {
    return when (muscleGroup) {
        MuscleGroup.CHEST, MuscleGroup.SHOULDERS -> Color(0xFFE91E63)
        MuscleGroup.BACK -> Color(0xFF3F51B5)
        MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.FOREARMS -> Color(0xFFFF9800)
        MuscleGroup.ABS, MuscleGroup.OBLIQUES -> Color(0xFF4CAF50)
        MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES -> Color(0xFF2196F3)
        MuscleGroup.CARDIO -> Color(0xFF9C27B0)
        else -> Color(0xFF607D8B)
    }
}

@Composable
fun getDifficultyColor(difficulty: com.arisefree.data.model.Difficulty): Color {
    return when (difficulty) {
        com.arisefree.data.model.Difficulty.BEGINNER -> Color(0xFF4CAF50)
        com.arisefree.data.model.Difficulty.INTERMEDIATE -> Color(0xFFFF9800)
        com.arisefree.data.model.Difficulty.ADVANCED -> Color(0xFFF44336)
    }
}

@Composable
fun getEquipmentIcon(equipment: Equipment): androidx.compose.ui.graphics.vector.ImageVector {
    return when (equipment) {
        Equipment.BODYWEIGHT -> Icons.Default.Accessibility
        Equipment.DUMBBELLS -> Icons.Default.FitnessCenter
        Equipment.BARBELL -> Icons.Default.FitnessCenter
        Equipment.KETTLEBELL -> Icons.Default.FitnessCenter
        Equipment.RESISTANCE_BANDS -> Icons.Default.Expand
        Equipment.CABLE_MACHINE -> Icons.Default.Settings
        Equipment.SMITH_MACHINE -> Icons.Default.Settings
        Equipment.PULL_UP_BAR -> Icons.Default.FitnessCenter
        Equipment.DIP_STATION -> Icons.Default.FitnessCenter
        Equipment.BENCH -> Icons.Default.Weekend
        Equipment.INCLINE_BENCH -> Icons.Default.Weekend
        Equipment.DECLINE_BENCH -> Icons.Default.Weekend
        Equipment.LEG_PRESS -> Icons.Default.DirectionsRun
        Equipment.LEG_EXTENSION -> Icons.Default.DirectionsRun
        Equipment.LEG_CURL -> Icons.Default.DirectionsRun
        Equipment.CARDIO_MACHINE -> Icons.Default.DirectionsRun
        Equipment.YOGA_MAT -> Icons.Default.SelfImprovement
        Equipment.FOAM_ROLLER -> Icons.Default.SportsGymnastics
        else -> Icons.Default.Construction
    }
}