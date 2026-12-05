package com.arisefree.presentation.workout

import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.CheckCircle
import androidx.compose.material3.icons.filled.Close
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Keyboard
import androidx.compose.material3.icons.filled.MoreVert
import androidx.compose.material3.icons.filled.Pause
import androidx.compose.material3.icons.filled.PlayArrow
import androidx.compose.material3.icons.filled.SkipNext
import androidx.compose.material3.icons.filled.SkipPrevious
import androidx.compose.material3.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.compose.navController
import com.arisefree.data.model.SetLog
import com.arisefree.data.model.Workout
import com.arisefree.data.model.WorkoutExercise
import com.arisefree.data.model.WorkoutSession
import com.arisefree.data.repository.ExerciseRepository
import com.arisefree.data.repository.SessionRepository
import com.arisefree.data.repository.TrackingRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.WorkoutPlayerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@Composable
fun WorkoutPlayerScreen(sessionId: String) {
    val viewModel: WorkoutPlayerViewModel = hiltViewModel()
    val navController = navController()
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionId) {
        viewModel.loadSession(sessionId)
    }

    // Handle rest timer completion
    LaunchedEffect(uiState.restTimerActive, uiState.restTimeRemaining) {
        if (uiState.restTimerActive && uiState.restTimeRemaining <= 0) {
            playCompletionSound(context)
            vibrateDevice(context)
            viewModel.onRestTimerComplete()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        // Top App Bar with timer
        TopAppBar(
            title = {
                Text(uiState.currentExercise?.exerciseName ?: "Workout", style = Typography.titleMedium, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
            },
            navigationIcon = {
                IconButton(onClick = { viewModel.showExitDialog() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Exit")
                }
            },
            actions = {
                // Main workout timer
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .width(100.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(formatDuration(uiState.workoutElapsedSeconds), style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
        )

        // Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .width("${uiState.progressPercent}%")
                    .height(4.dp)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    .animateContentSize()
            )
        }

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
            } else if (uiState.showRestTimer) {
                RestTimerOverlay(
                    timeRemaining = uiState.restTimeRemaining,
                    onSkip = { viewModel.skipRest() },
                    onCancel = { viewModel.cancelRest() }
                )
            } else {
                uiState.currentExercise?.let { exercise ->
                    CurrentExerciseView(
                        exercise = exercise,
                        exerciseIndex = uiState.currentExerciseIndex,
                        totalExercises = uiState.totalExercises,
                        sets = uiState.currentExerciseSets,
                        onSetComplete = { setIndex, weight, reps, rpe ->
                            viewModel.completeSet(setIndex, weight, reps, rpe)
                        },
                        onNextExercise = { viewModel.nextExercise() },
                        onPreviousExercise = { viewModel.previousExercise() },
                        onStartRest = { restTime ->
                            viewModel.startRestTimer(restTime)
                        },
                        onFinishWorkout = { viewModel.showFinishDialog() }
                    )
                }
            }
        }

        // Bottom Navigation for exercises
        if (!uiState.showRestTimer && uiState.totalExercises > 1) {
            ExerciseNavigator(
                currentIndex = uiState.currentExerciseIndex,
                totalExercises = uiState.totalExercises,
                onExerciseClick = { index -> viewModel.goToExercise(index) }
            )
        }
    }
}

@Composable
fun RestTimerOverlay(
    timeRemaining: Int,
    onSkip: () -> Unit,
    onCancel: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Background dim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
        )

        // Timer Card
        Card(
            modifier = Modifier
                .padding(32.dp)
                .width(300.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Rest Timer", style = Typography.titleMedium)
                Spacer(modifier = Modifier.height(24.dp))

                // Circular progress
                Box(
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier.size(160.dp)
                    ) {
                        val progress = 1f - (timeRemaining.toFloat() / 180f).coerceIn(0f, 1f)
                        val sweepAngle = 360 * progress

                        // Background circle
                        drawArc(
                            color = colorScheme.primary.copy(alpha = 0.2f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.Stroke(width = 12.dp.toPx()),
                            size = Size(160.dp.toPx(), 160.dp.toPx())
                        )

                        // Progress circle
                        drawArc(
                            color = colorScheme.primary,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.Stroke(width = 12.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                            size = Size(160.dp.toPx(), 160.dp.toPx())
                        )
                    }

                    Text(formatDuration(timeRemaining), style = Typography.displayLarge.copy(fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace))
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Prepare for next set", style = Typography.bodyMedium)

                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = colorScheme.surfaceVariant,
                            contentColor = colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Skip Rest")
                    }
                }
            }
        }
    }
}

@Composable
fun CurrentExerciseView(
    exercise: WorkoutExercise,
    exerciseIndex: Int,
    totalExercises: Int,
    sets: List<SetLog>,
    onSetComplete: (Int, Double, Int, Double) -> Unit,
    onNextExercise: () -> Unit,
    onPreviousExercise: () -> Unit,
    onStartRest: (Int) -> Unit,
    onFinishWorkout: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Exercise header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(colorScheme.primaryContainer)
                        .clip(RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${exerciseIndex + 1}", style = Typography.titleMedium.copy(color = colorScheme.primary, fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(exercise.exerciseName, style = Typography.titleLarge)
                    if (exercise.notes.isNotBlank()) {
                        Text(exercise.notes, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Superset indicator
            if (exercise.isSuperset) {
                androidx.compose.material3.Chip(
                    onClick = {},
                    label = { Text("Superset ${exercise.supersetGroup}") },
                    leadingIcon = { Icon(Icons.Default.CompareArrows, contentDescription = "Superset", modifier = Modifier.size(16.dp)) },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = colorScheme.tertiaryContainer,
                        contentColor = colorScheme.onTertiaryContainer
                    )
                )
            }
        }

        // Sets List
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            exercise.sets.indices.forEach { setIndex ->
                val setLog = sets.find { it.setNumber == setIndex + 1 }
                val isCompleted = setLog?.isCompleted == true
                val isCurrent = !isCompleted && (sets.take(setIndex).all { it.isCompleted == true })

                SetRow(
                    setNumber = setIndex + 1,
                    targetReps = exercise.targetReps,
                    targetWeight = exercise.targetWeight,
                    restTime = exercise.restTimeSeconds,
                    loggedSet = setLog,
                    isCurrent = isCurrent,
                    onComplete = { weight, reps, rpe ->
                        onSetComplete(setIndex, weight, reps, rpe)
                        if (setIndex < exercise.sets - 1) {
                            onStartRest(exercise.restTimeSeconds)
                        } else if (exerciseIndex < totalExercises - 1) {
                            onNextExercise()
                        } else {
                            onFinishWorkout()
                        }
                    }
                )
            }
        }

        // Navigation
        if (totalExercises > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onPreviousExercise,
                    enabled = exerciseIndex > 0,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous")
                    Text("Previous")
                }

                Button(
                    onClick = onNextExercise,
                    enabled = exerciseIndex < totalExercises - 1
                ) {
                    Text("Next")
                    Icon(Icons.Default.SkipNext, contentDescription = "Next")
                }
            }
        }
    }
}

@Composable
fun SetRow(
    setNumber: Int,
    targetReps: Int,
    targetWeight: Double,
    restTime: Int,
    loggedSet: SetLog?,
    isCurrent: Boolean,
    onComplete: (Double, Int, Double) -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    val isCompleted = loggedSet?.isCompleted == true

    val weightState = remember { mutableStateOf(loggedSet?.weight ?: targetWeight) }
    val repsState = remember { mutableStateOf(loggedSet?.reps ?: targetReps) }
    val rpeState = remember { mutableStateOf(loggedSet?.rpe ?: 0.0) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isCompleted) colorScheme.primaryContainer.copy(alpha = 0.3f)
            else if (isCurrent) colorScheme.primaryContainer.copy(alpha = 0.1f)
            else colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isCurrent) androidx.compose.ui.graphics.Outline.Border(2.dp, colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Set number / completion
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = colorScheme.primary, modifier = Modifier.size(28.dp))
                } else {
                    Text(setNumber.toString(), style = Typography.titleMedium.copy(
                        color = if (isCurrent) colorScheme.primary else colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    ))
                }
            }

            // Weight input
            if (targetWeight > 0) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Weight (kg)", style = Typography.labelSmall, color = colorScheme.onSurfaceVariant)
                    TextField(
                        value = weightState.value.toString(),
                        onValueChange = { weightState.value = it.toDoubleOrNull() ?: targetWeight },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Number
                        ),
                        enabled = !isCompleted
                    )
                }
            }

            // Reps input
            Column(modifier = Modifier.weight(1f)) {
                Text("Reps", style = Typography.labelSmall, color = colorScheme.onSurfaceVariant)
                TextField(
                    value = repsState.value.toString(),
                    onValueChange = { repsState.value = it.toIntOrNull() ?: targetReps },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    enabled = !isCompleted
                )
            }

            // RPE input
            Column(modifier = Modifier.weight(1f)) {
                Text("RPE", style = Typography.labelSmall, color = colorScheme.onSurfaceVariant)
                TextField(
                    value = if (rpeState.value > 0) rpeState.value.toString() else "",
                    onValueChange = { rpeState.value = it.toDoubleOrNull() ?: 0.0 },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    enabled = !isCompleted
                )
            }

            // Complete button
            if (!isCompleted) {
                Button(
                    onClick = { onComplete(weightState.value, repsState.value, rpeState.value) },
                    enabled = isCurrent
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Complete")
                }
            } else {
                // Show logged values
                Column(
                    modifier = Modifier.width(80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("${loggedSet?.weight?.toInt() ?: 0}kg × ${loggedSet?.reps ?: 0}", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
                    if (loggedSet?.rpe != null && loggedSet!!.rpe > 0) {
                        Text("RPE ${loggedSet.rpe}", style = Typography.labelSmall, color = colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseNavigator(
    currentIndex: Int,
    totalExercises: Int,
    onExerciseClick: (Int) -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(60.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
        ) {
            items(totalExercises) { index ->
                val isCurrent = index == currentIndex
                val isCompleted = index < currentIndex // Simplified

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (isCurrent) colorScheme.primary
                            else if (isCompleted) colorScheme.primaryContainer
                            else colorScheme.surfaceVariant
                        )
                        .clip(RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = "Completed", tint = colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                    } else {
                        Text("${index + 1}", style = Typography.titleSmall.copy(
                            color = if (isCurrent) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        ))
                    }
                }
            }
        }
    }
}

@Composable
fun formatDuration(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, secs) else String.format("%02d:%02d", minutes, secs)
}

private fun playCompletionSound(context: android.content.Context) {
    try {
        val mediaPlayer = MediaPlayer.create(context, android.R.raw.notification)
        mediaPlayer?.start()
        mediaPlayer?.setOnCompletionListener { it.release() }
    } catch (e: Exception) {
        // Ignore
    }
}

private fun vibrateDevice(context: android.content.Context) {
    try {
        val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(100)
        }
    } catch (e: Exception) {
        // Ignore
    }
}