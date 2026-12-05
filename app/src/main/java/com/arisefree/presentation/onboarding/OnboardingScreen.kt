package com.arisefree.presentation.onboarding

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.ArrowForward
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.arisefree.data.model.ActivityLevel
import com.arisefree.data.model.Equipment
import com.arisefree.data.model.FitnessGoal
import com.arisefree.data.model.FitnessLevel
import com.arisefree.data.model.Gender
import com.arisefree.data.model.UnitSystem
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.OnboardingViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val viewModel: OnboardingViewModel = hiltViewModel()

    val step by viewModel.step.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val name by viewModel.name.collectAsStateWithLifecycle()
    val gender by viewModel.gender.collectAsStateWithLifecycle()
    val dateOfBirth by viewModel.dateOfBirth.collectAsStateWithLifecycle()
    val height by viewModel.height.collectAsStateWithLifecycle()
    val weight by viewModel.weight.collectAsStateWithLifecycle()
    val fitnessLevel by viewModel.fitnessLevel.collectAsStateWithLifecycle()
    val primaryGoal by viewModel.primaryGoal.collectAsStateWithLifecycle()
    val secondaryGoals by viewModel.secondaryGoals.collectAsStateWithLifecycle()
    val activityLevel by viewModel.activityLevel.collectAsStateWithLifecycle()
    val availableEquipment by viewModel.availableEquipment.collectAsStateWithLifecycle()
    val preferredUnits by viewModel.preferredUnits.collectAsStateWithLifecycle()

    val canProceed = remember { mutableStateOf(false) }

    LaunchedEffect(step) {
        canProceed.value = viewModel.validateCurrentStep()
    }

    LaunchedEffect(listOf(name, gender, dateOfBirth, height, weight, fitnessLevel, primaryGoal, secondaryGoals, activityLevel, availableEquipment)) {
        canProceed.value = viewModel.validateCurrentStep()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        // Progress Bar
        OnboardingProgressBar(currentStep = step, totalSteps = 7)

        // Content
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            when (step) {
                0 -> OnboardingStepName(
                    name = name,
                    onNameChange = { viewModel.setName(it) },
                    canProceed = canProceed.value,
                    onNext = { viewModel.nextStep() }
                )
                1 -> OnboardingStepProfile(
                    gender = gender,
                    onGenderChange = { viewModel.setGender(it) },
                    dateOfBirth = dateOfBirth,
                    onDateChange = { viewModel.setDateOfBirth(it) },
                    canProceed = canProceed.value,
                    onNext = { viewModel.nextStep() },
                    onBack = { viewModel.previousStep() }
                )
                2 -> OnboardingStepBodyMetrics(
                    height = height,
                    onHeightChange = { viewModel.setHeight(it) },
                    weight = weight,
                    onWeightChange = { viewModel.setWeight(it) },
                    preferredUnits = preferredUnits,
                    onUnitsChange = { viewModel.setPreferredUnits(it) },
                    canProceed = canProceed.value,
                    onNext = { viewModel.nextStep() },
                    onBack = { viewModel.previousStep() }
                )
                3 -> OnboardingStepFitnessLevel(
                    fitnessLevel = fitnessLevel,
                    onLevelChange = { viewModel.setFitnessLevel(it) },
                    canProceed = canProceed.value,
                    onNext = { viewModel.nextStep() },
                    onBack = { viewModel.previousStep() }
                )
                4 -> OnboardingStepGoals(
                    primaryGoal = primaryGoal,
                    onPrimaryGoalChange = { viewModel.setPrimaryGoal(it) },
                    secondaryGoals = secondaryGoals,
                    onSecondaryGoalToggle = { viewModel.toggleSecondaryGoal(it) },
                    canProceed = canProceed.value,
                    onNext = { viewModel.nextStep() },
                    onBack = { viewModel.previousStep() }
                )
                5 -> OnboardingStepActivity(
                    activityLevel = activityLevel,
                    onLevelChange = { viewModel.setActivityLevel(it) },
                    canProceed = canProceed.value,
                    onNext = { viewModel.nextStep() },
                    onBack = { viewModel.previousStep() }
                )
                6 -> OnboardingStepEquipment(
                    availableEquipment = availableEquipment,
                    onEquipmentToggle = { viewModel.toggleEquipment(it) },
                    onFinish = {
                        viewModel.completeOnboarding()
                        onFinish()
                    },
                    onBack = { viewModel.previousStep() },
                    isLoading = isLoading
                )
            }
        }
    }
}

@Composable
fun OnboardingProgressBar(currentStep: Int, totalSteps: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (0 until totalSteps).forEach { index ->
                val isActive = index <= currentStep
                val progress = if (index < currentStep) 1f else if (index == currentStep) 0.5f else 0f

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.LightGray.copy(alpha = 0.3f))
                    )
                    Box(
                        modifier = Modifier
                            .width((progress * 100).toInt().dp)
                            .height(4.dp)
                            .background(if (isActive) Color(0xFF00D4AA) else Color.Gray)
                            .animateContentSize()
                    )
                }
                if (index < totalSteps - 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}

// Step 0: Name
@Composable
fun OnboardingStepName(
    name: String,
    onNameChange: (String) -> Unit,
    canProceed: Boolean,
    onNext: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("What's your name?", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("We'll personalize your experience", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        TextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Enter your name") },
            modifier = Modifier.fillMaxWidth().width(300.dp),
            singleLine = true,
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                imeAction = androidx.compose.ui.text.input.ImeAction.Next
            ),
            keyboardActions = androidx.compose.ui.text.input.KeyboardActions(onNext = onNext)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNext,
            enabled = canProceed,
            modifier = Modifier.fillMaxWidth().width(300.dp)
        ) {
            Text("Continue")
        }
    }
}

// Step 1: Profile (Gender, DOB)
@Composable
fun OnboardingStepProfile(
    gender: com.arisefree.data.model.Gender?,
    onGenderChange: (com.arisefree.data.model.Gender) -> Unit,
    dateOfBirth: Long?,
    onDateChange: (Long) -> Unit,
    canProceed: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Tell us about yourself", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("This helps us calculate your metrics", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        // Gender Selection
        Text("Gender", style = Typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            com.arisefree.data.model.Gender.values().filter { it != com.arisefree.data.model.Gender.NOT_SPECIFIED }.forEach { g ->
                GenderOptionCard(
                    gender = g,
                    isSelected = gender == g,
                    onClick = { onGenderChange(g) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Date of Birth
        Text("Date of Birth", style = Typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        DatePickerField(
            selectedDate = dateOfBirth,
            onDateSelected = onDateChange
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(onClick = onNext, enabled = canProceed, modifier = Modifier.weight(1f)) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun GenderOptionCard(
    gender: com.arisefree.data.model.Gender,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .height(100.dp)
            .fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
            contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected) androidx.compose.ui.graphics.Outline.Border(2.dp, colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = when (gender) {
                    com.arisefree.data.model.Gender.MALE -> Icons.Default.Male
                    com.arisefree.data.model.Gender.FEMALE -> Icons.Default.Female
                    else -> Icons.Default.Transgender
                },
                contentDescription = gender.displayName,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(gender.displayName, style = Typography.titleMedium)
        }
    }
}

@Composable
fun DatePickerField(
    selectedDate: Long?,
    onDateSelected: (Long) -> Unit
) {
    val text = selectedDate?.let {
        java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
    } ?: "Select date"

    androidx.compose.material3.OutlinedTextField(
        value = text,
        onValueChange = {},
        label = { Text("Date of Birth") },
        readOnly = true,
        modifier = Modifier.fillMaxWidth().width(300.dp),
        trailingIcon = {
            Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar")
        },
        onClick = {
            // In a real app, show DatePickerDialog
            // For now, just set a default
            onDateSelected(System.currentTimeMillis() - 25L * 365 * 24 * 60 * 60 * 1000)
        }
    )
}

// Step 2: Body Metrics
@Composable
fun OnboardingStepBodyMetrics(
    height: Double?,
    onHeightChange: (Double) -> Unit,
    weight: Double?,
    onWeightChange: (Double) -> Unit,
    preferredUnits: com.arisefree.data.model.UnitSystem,
    onUnitsChange: (com.arisefree.data.model.UnitSystem) -> Unit,
    canProceed: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Your body metrics", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Used for BMI and calorie calculations", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        // Units Toggle
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Units", style = Typography.titleMedium)
            Spacer(modifier = Modifier.width(24.dp))
            androidx.compose.material3.SegmentedButton(
                selected = { preferredUnits == com.arisefree.data.model.UnitSystem.METRIC },
                onClick = { onUnitsChange(com.arisefree.data.model.UnitSystem.METRIC) }
            ) {
                Text("Metric")
            }
            androidx.compose.material3.SegmentedButton(
                selected = { preferredUnits == com.arisefree.data.model.UnitSystem.IMPERIAL },
                onClick = { onUnitsChange(com.arisefree.data.model.UnitSystem.IMPERIAL) }
            ) {
                Text("Imperial")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Height & Weight Fields
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(preferredUnits.heightUnit, style = Typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = height?.toString() ?: "",
                    onValueChange = { it.toDoubleOrNull()?.let(onHeightChange) },
                    label = { Text("Height") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(preferredUnits.weightUnit, style = Typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = weight?.toString() ?: "",
                    onValueChange = { it.toDoubleOrNull()?.let(onWeightChange) },
                    label = { Text("Weight") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(onClick = onNext, enabled = canProceed, modifier = Modifier.weight(1f)) {
                Text("Continue")
            }
        }
    }
}

// Step 3: Fitness Level
@Composable
fun OnboardingStepFitnessLevel(
    fitnessLevel: com.arisefree.data.model.FitnessLevel?,
    onLevelChange: (com.arisefree.data.model.FitnessLevel) -> Unit,
    canProceed: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("What's your fitness level?", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("We'll match programs to your experience", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            com.arisefree.data.model.FitnessLevel.values().forEach { level ->
                FitnessLevelCard(
                    level = level,
                    isSelected = fitnessLevel == level,
                    onClick = { onLevelChange(level) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(onClick = onNext, enabled = canProceed, modifier = Modifier.weight(1f)) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun FitnessLevelCard(
    level: com.arisefree.data.model.FitnessLevel,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    val descriptions = mapOf(
        com.arisefree.data.model.FitnessLevel.BEGINNER to "New to exercise, learning basics",
        com.arisefree.data.model.FitnessLevel.NOVICE to "Some experience, building consistency",
        com.arisefree.data.model.FitnessLevel.INTERMEDIATE to "Regular training, good form",
        com.arisefree.data.model.FitnessLevel.ADVANCED to "Experienced, high intensity",
        com.arisefree.data.model.FitnessLevel.ELITE to "Competitive athlete level"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
            contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected) androidx.compose.ui.graphics.Outline.Border(2.dp, colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(level.level.toString(), style = Typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant
                ))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(level.displayName, style = Typography.titleMedium)
                Text(descriptions[level] ?: "", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
        }
    }
}

// Step 4: Goals
@Composable
fun OnboardingStepGoals(
    primaryGoal: com.arisefree.data.model.FitnessGoal?,
    onPrimaryGoalChange: (com.arisefree.data.model.FitnessGoal) -> Unit,
    secondaryGoals: List<com.arisefree.data.model.FitnessGoal>,
    onSecondaryGoalToggle: (com.arisefree.data.model.FitnessGoal) -> Unit,
    canProceed: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("What's your main goal?", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Pick one primary and any secondary goals", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        // Primary Goal
        Text("Primary Goal", style = Typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            com.arisefree.data.model.FitnessGoal.values().forEach { goal ->
                GoalOptionCard(
                    goal = goal,
                    isSelected = primaryGoal == goal,
                    isPrimary = true,
                    onClick = { onPrimaryGoalChange(goal) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Secondary Goals
        Text("Secondary Goals (optional)", style = Typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            com.arisefree.data.model.FitnessGoal.values().filter { it != primaryGoal }.forEach { goal ->
                GoalOptionCard(
                    goal = goal,
                    isSelected = secondaryGoals.contains(goal),
                    isPrimary = false,
                    onClick = { onSecondaryGoalToggle(goal) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(onClick = onNext, enabled = canProceed, modifier = Modifier.weight(1f)) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun GoalOptionCard(
    goal: com.arisefree.data.model.FitnessGoal,
    isSelected: Boolean,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    val icons = mapOf(
        com.arisefree.data.model.FitnessGoal.BUILD_MUSCLE to Icons.Default.FitnessCenter,
        com.arisefree.data.model.FitnessGoal.LOSE_FAT to Icons.Default.LocalFireDepartment,
        com.arisefree.data.model.FitnessGoal.GAIN_STRENGTH to Icons.Default.FitnessCenter,
        com.arisefree.data.model.FitnessGoal.IMPROVE_ENDURANCE to Icons.Default.DirectionsRun,
        com.arisefree.data.model.FitnessGoal.INCREASE_FLEXIBILITY to Icons.Default.SelfImprovement,
        com.arisefree.data.model.FitnessGoal.REHABILITATION to Icons.Default.Healing,
        com.arisefree.data.model.FitnessGoal.GENERAL_FITNESS to Icons.Default.Favorite,
        com.arisefree.data.model.FitnessGoal.SPORTS_PERFORMANCE to Icons.Default.Sports
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected)
                if (isPrimary) colorScheme.primaryContainer else colorScheme.secondaryContainer
            else colorScheme.surfaceVariant,
            contentColor = if (isSelected)
                if (isPrimary) colorScheme.onPrimaryContainer else colorScheme.onSecondaryContainer
            else colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) androidx.compose.ui.graphics.Outline.Border(2.dp, if (isPrimary) colorScheme.primary else colorScheme.secondary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icons[goal] ?: Icons.Default.FitnessCenter,
                contentDescription = goal.displayName,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(goal.displayName, style = Typography.titleMedium, modifier = Modifier.weight(1f))
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = if (isPrimary) colorScheme.primary else colorScheme.secondary)
            }
        }
    }
}

// Step 5: Activity Level
@Composable
fun OnboardingStepActivity(
    activityLevel: com.arisefree.data.model.ActivityLevel?,
    onLevelChange: (com.arisefree.data.model.ActivityLevel) -> Unit,
    canProceed: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("How active are you?", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Helps calculate your daily calorie needs", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            com.arisefree.data.model.ActivityLevel.values().forEach { level ->
                ActivityLevelCard(
                    level = level,
                    isSelected = activityLevel == level,
                    onClick = { onLevelChange(level) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(onClick = onNext, enabled = canProceed, modifier = Modifier.weight(1f)) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun ActivityLevelCard(
    level: com.arisefree.data.model.ActivityLevel,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    val descriptions = mapOf(
        com.arisefree.data.model.ActivityLevel.SEDENTARY to "Little to no exercise",
        com.arisefree.data.model.ActivityLevel.LIGHTLY_ACTIVE to "Light exercise 1-3 days/week",
        com.arisefree.data.model.ActivityLevel.MODERATELY_ACTIVE to "Moderate exercise 3-5 days/week",
        com.arisefree.data.model.ActivityLevel.VERY_ACTIVE to "Hard exercise 6-7 days/week",
        com.arisefree.data.model.ActivityLevel.EXTREMELY_ACTIVE to "Very hard exercise, physical job"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
            contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) androidx.compose.ui.graphics.Outline.Border(2.dp, colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(level.displayName, style = Typography.titleMedium)
                Text(descriptions[level] ?: "", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = colorScheme.primary)
            }
        }
    }
}

// Step 6: Equipment
@Composable
fun OnboardingStepEquipment(
    availableEquipment: List<com.arisefree.data.model.Equipment>,
    onEquipmentToggle: (com.arisefree.data.model.Equipment) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("What equipment do you have?", style = Typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Select all that apply (optional)", style = Typography.bodyLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxWidth().width(300.dp).height(300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(com.arisefree.data.model.Equipment.values().filter { it != com.arisefree.data.model.Equipment.OTHER }) { equipment ->
                EquipmentOptionCard(
                    equipment = equipment,
                    isSelected = availableEquipment.contains(equipment),
                    onClick = { onEquipmentToggle(equipment) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().width(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(
                onClick = onFinish,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Get Started")
                }
            }
        }
    }
}

@Composable
fun EquipmentOptionCard(
    equipment: com.arisefree.data.model.Equipment,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
            contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = getEquipmentIcon(equipment),
                contentDescription = equipment.displayName,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(equipment.displayName, style = Typography.titleMedium, modifier = Modifier.weight(1f))
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = colorScheme.primary)
            }
        }
    }
}

@Composable
fun getEquipmentIcon(equipment: com.arisefree.data.model.Equipment): ImageVector {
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