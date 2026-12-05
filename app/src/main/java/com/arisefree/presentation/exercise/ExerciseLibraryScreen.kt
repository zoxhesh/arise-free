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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Chip
import androidx.compose.material3.Icon
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.FilterList
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Search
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
import com.arisefree.data.model.Exercise
import com.arisefree.data.model.MuscleGroup
import com.arisefree.data.model.Equipment
import com.arisefree.data.model.Difficulty
import com.arisefree.data.model.ExerciseType
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.ExerciseLibraryViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Composable
fun ExerciseLibraryScreen(onExerciseClick: (String) -> Unit) {
    val viewModel: ExerciseLibraryViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Exercises", style = Typography.titleLarge) },
            actions = {
                IconButton(onClick = { /* Show filter dialog */ }) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filter")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
        )

        // Search Bar
        androidx.compose.material3.SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            text = uiState.searchQuery,
            onTextChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Search exercises...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") }
        )

        // Filter Chips
        FilterChipsRow(
            selectedMuscleGroup = uiState.selectedMuscleGroup,
            onMuscleGroupChange = { viewModel.setMuscleGroup(it) },
            selectedEquipment = uiState.selectedEquipment,
            onEquipmentChange = { viewModel.setEquipment(it) },
            selectedDifficulty = uiState.selectedDifficulty,
            onDifficultyChange = { viewModel.setDifficulty(it) },
            selectedType = uiState.selectedType,
            onTypeChange = { viewModel.setType(it) }
        )

        // Exercises List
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
            } else if (uiState.filteredExercises.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = "No exercises", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No exercises found", style = Typography.titleMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Try adjusting your filters", style = Typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filteredExercises) { exercise ->
                        ExerciseListItem(
                            exercise = exercise,
                            onClick = { onExerciseClick(exercise.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    selectedMuscleGroup: MuscleGroup?,
    onMuscleGroupChange: (MuscleGroup?) -> Unit,
    selectedEquipment: Equipment?,
    onEquipmentChange: (Equipment?) -> Unit,
    selectedDifficulty: Difficulty?,
    onDifficultyChange: (Difficulty?) -> Unit,
    selectedType: ExerciseType?,
    onTypeChange: (ExerciseType?) -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Muscle Group filter
        item {
            FilterChip(
                selected = selectedMuscleGroup != null,
                onClick = { onMuscleGroupChange(if (selectedMuscleGroup != null) null else MuscleGroup.CHEST) },
                label = { Text(selectedMuscleGroup?.displayName ?: "Muscle") },
                leadingIcon = { if (selectedMuscleGroup != null) Icon(Icons.Default.Check, contentDescription = "Selected") },
                colors = androidx.compose.material3.FilterChipDefaults.colors(
                    selectedContainerColor = colorScheme.primaryContainer,
                    selectedContentColor = colorScheme.onPrimaryContainer
                )
            )
        }
        // Equipment filter
        item {
            FilterChip(
                selected = selectedEquipment != null,
                onClick = { onEquipmentChange(if (selectedEquipment != null) null else Equipment.BODYWEIGHT) },
                label = { Text(selectedEquipment?.displayName ?: "Equipment") },
                leadingIcon = { if (selectedEquipment != null) Icon(Icons.Default.Check, contentDescription = "Selected") },
                colors = androidx.compose.material3.FilterChipDefaults.colors(
                    selectedContainerColor = colorScheme.secondaryContainer,
                    selectedContentColor = colorScheme.onSecondaryContainer
                )
            )
        }
        // Difficulty filter
        item {
            FilterChip(
                selected = selectedDifficulty != null,
                onClick = { onDifficultyChange(if (selectedDifficulty != null) null else Difficulty.BEGINNER) },
                label = { Text(selectedDifficulty?.displayName ?: "Difficulty") },
                leadingIcon = { if (selectedDifficulty != null) Icon(Icons.Default.Check, contentDescription = "Selected") },
                colors = androidx.compose.material3.FilterChipDefaults.colors(
                    selectedContainerColor = colorScheme.tertiaryContainer,
                    selectedContentColor = colorScheme.onTertiaryContainer
                )
            )
        }
        // Type filter
        item {
            FilterChip(
                selected = selectedType != null,
                onClick = { onTypeChange(if (selectedType != null) null else ExerciseType.STRENGTH) },
                label = { Text(selectedType?.displayName ?: "Type") },
                leadingIcon = { if (selectedType != null) Icon(Icons.Default.Check, contentDescription = "Selected") },
                colors = androidx.compose.material3.FilterChipDefaults.colors(
                    selectedContainerColor = colorScheme.surfaceVariant,
                    selectedContentColor = colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun ExerciseListItem(
    exercise: Exercise,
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
            // Muscle group indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(getMuscleColor(exercise.muscleGroup))
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.name, style = Typography.titleMedium, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Chip(
                        onClick = {},
                        label = { Text(exercise.muscleGroup.displayName) },
                        colors = androidx.compose.material3.ChipDefaults.colors(
                            containerColor = getMuscleColor(exercise.muscleGroup).copy(alpha = 0.2f),
                            contentColor = getMuscleColor(exercise.muscleGroup)
                        )
                    )
                    Chip(
                        onClick = {},
                        label = { Text(exercise.equipment.displayName) },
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
                }
            }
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
fun getDifficultyColor(difficulty: Difficulty): Color {
    return when (difficulty) {
        Difficulty.BEGINNER -> Color(0xFF4CAF50)
        Difficulty.INTERMEDIATE -> Color(0xFFFF9800)
        Difficulty.ADVANCED -> Color(0xFFF44336)
    }
}