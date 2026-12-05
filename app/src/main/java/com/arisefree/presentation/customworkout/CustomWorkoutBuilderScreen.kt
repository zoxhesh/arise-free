package com.arisefree.presentation.customworkout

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.Delete
import androidx.compose.material3.icons.filled.DragIndicator
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Save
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
import androidx.navigation.NavController
import androidx.navigation.compose.navController
import com.arisefree.data.model.Exercise
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutExercise
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.CustomWorkoutBuilderViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun CustomWorkoutBuilderScreen(onSave: () -> Unit) {
    val viewModel: CustomWorkoutBuilderViewModel = hiltViewModel()
    val navController = navController()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Create Workout", style = Typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { viewModel.showSaveDialog() }) {
                    Icon(Icons.Default.Save, contentDescription = "Save")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
        )

        // Workout Name
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            TextField(
                value = uiState.workoutName,
                onValueChange = { viewModel.setWorkoutName(it) },
                label = { Text("Workout Name") },
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Enter workout name") }
            )
        }

        // Search Exercises
        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            text = uiState.searchQuery,
            onTextChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Search exercises to add...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") }
        )

        // Selected Exercises
        Text("Your Workout (${uiState.selectedExercises.size} exercises)", style = Typography.titleMedium, modifier = Modifier.padding(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState.selectedExercises.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = "Add exercises", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No exercises added yet", style = Typography.titleMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Search and add exercises above", style = Typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                itemsIndexed(uiState.selectedExercises) { index, exercise ->
                    item {
                        CustomWorkoutExerciseItem(
                            exercise = exercise,
                            index = index,
                            onRepsChange = { reps -> viewModel.updateExerciseReps(index, reps) },
                            onSetsChange = { sets -> viewModel.updateExerciseSets(index, sets) },
                            onWeightChange = { weight -> viewModel.updateExerciseWeight(index, weight) },
                            onRestChange = { rest -> viewModel.updateExerciseRest(index, rest) },
                            onDelete = { viewModel.removeExercise(index) },
                            onMoveUp = { if (index > 0) viewModel.moveExercise(index, index - 1) },
                            onMoveDown = { if (index < uiState.selectedExercises.size - 1) viewModel.moveExercise(index, index + 1) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomWorkoutExerciseItem(
    exercise: WorkoutExercise,
    index: Int,
    onRepsChange: (Int) -> Unit,
    onSetsChange: (Int) -> Unit,
    onWeightChange: (Double) -> Unit,
    onRestChange: (Int) -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Drag handle
                IconButton(onClick = { /* Drag handling */ }) {
                    Icon(Icons.Default.DragIndicator, contentDescription = "Drag to reorder")
                }
                Spacer(modifier = Modifier.width(8.dp))

                // Exercise name
                Text("${index + 1}. ${exercise.exerciseName}", style = Typography.titleMedium, modifier = Modifier.weight(1f))

                // Move buttons
                IconButton(onClick = onMoveUp, enabled = index > 0) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move up")
                }
                IconButton(onClick = onMoveDown, enabled = index < 100) { // Would check actual size
                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move down")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = colorScheme.error)
                }
            }

            // Exercise config
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ConfigField(label = "Sets", value = exercise.sets.toString(), onChange = { it.toIntOrNull()?.let(onSetsChange) }, unit = "")
                ConfigField(label = "Reps", value = exercise.targetReps.toString(), onChange = { it.toIntOrNull()?.let(onRepsChange) }, unit = "")
                ConfigField(label = "Weight", value = exercise.targetWeight.toString(), onChange = { it.toDoubleOrNull()?.let(onWeightChange) }, unit = "kg")
                ConfigField(label = "Rest", value = exercise.restTimeSeconds.toString(), onChange = { it.toIntOrNull()?.let(onRestChange) }, unit = "s")
            }
        }
    }
}

@Composable
fun ConfigField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    unit: String
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
        Text(label, style = Typography.labelSmall, color = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        TextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            ),
            trailingIcon = { if (unit.isNotBlank()) Text(unit, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant) }
        )
    }
}