package com.arisefree.presentation.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowForward
import androidx.compose.material3.icons.filled.Edit
import androidx.compose.material3.icons.filled.EmojiEvents
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.LineWeight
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
import androidx.navigation.NavController
import androidx.navigation.compose.navController
import com.arisefree.data.model.Achievement
import com.arisefree.data.model.UserProfile
import com.arisefree.data.repository.ProfileRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(onSettingsClick: () -> Unit) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val navController = navController()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Profile", style = Typography.titleLarge) },
            actions = {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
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
                uiState.profile?.let { profile ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Profile Header
                        item { ProfileHeader(profile = profile, onEditClick = { /* Nav to edit */ }) }

                        // Stats
                        item { ProfileStats(stats = uiState.stats) }

                        // Achievements
                        if (uiState.achievements.isNotEmpty()) {
                            item { AchievementsSection(achievements = uiState.achievements) }
                        }

                        // Account actions
                        item { AccountActionsSection() }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(profile: UserProfile, onEditClick: () -> Unit) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(colorScheme.primaryContainer)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(profile.name.take(1).uppercase(), style = Typography.displayLarge.copy(
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold
                ))
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(profile.name, style = Typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("${profile.fitnessLevel.displayName} • ${profile.primaryGoal.displayName}", style = Typography.bodyMedium, color = colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(16.dp))

            // Level progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProfileStat(label = "Level", value = profile.fitnessLevel.level.toString(), icon = Icons.Default.EmojiEvents)
                ProfileStat(label = "Height", value = "${profile.height.toInt()} cm", icon = Icons.Default.LineWeight)
                ProfileStat(label = "Weight", value = "${profile.weight.toInt()} kg", icon = Icons.Default.FitnessCenter)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onEditClick) {
                Text("Edit Profile")
            }
        }
    }
}

@Composable
fun ProfileStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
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
fun ProfileStats(stats: ProfileStats) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Statistics", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatItem(label = "Workouts", value = stats.totalWorkouts.toString(), icon = Icons.Default.FitnessCenter)
                StatItem(label = "Hours", value = String.format("%.1f", stats.totalHours), icon = Icons.Default.Timer)
                StatItem(label = "Volume", value = formatVolume(stats.totalVolume), icon = Icons.Default.LineWeight)
                StatItem(label = "Streak", value = "${stats.currentStreak} days", icon = Icons.Default.LocalFireDepartment)
            }
        }
    }
}

@Composable
fun AchievementsSection(achievements: List<Achievement>) {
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
                Text("Achievements", style = Typography.titleMedium)
                Text("${achievements.count { it.isUnlocked }}/${achievements.size} unlocked", style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)
            ) {
                items(achievements) { achievement ->
                    AchievementCard(achievement = achievement)
                }
            }
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.size(80.dp, 100.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (achievement.isUnlocked) colorScheme.surface else colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = getAchievementIcon(achievement.type),
                contentDescription = achievement.title,
                tint = if (achievement.isUnlocked) colorScheme.primary else colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(achievement.title, style = Typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2)
            if (achievement.isUnlocked) {
                androidx.compose.material3.Chip(
                    onClick = {},
                    label = { Text("Unlocked") },
                    colors = androidx.compose.material3.ChipDefaults.colors(
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    }
}

@Composable
fun getAchievementIcon(type: com.arisefree.data.model.AchievementType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        com.arisefree.data.model.AchievementType.FIRST_WORKOUT -> Icons.Default.FitnessCenter
        com.arisefree.data.model.AchievementType.WORKOUT_STREAK -> Icons.Default.LocalFireDepartment
        com.arisefree.data.model.AchievementType.TOTAL_WORKOUTS -> Icons.Default.FormatListNumbered
        com.arisefree.data.model.AchievementType.TOTAL_VOLUME -> Icons.Default.LineWeight
        com.arisefree.data.model.AchievementType.PR_BENCH_PRESS, com.arisefree.data.model.AchievementType.PR_SQUAT, com.arisefree.data.model.AchievementType.PR_DEADLIFT -> Icons.Default.EmojiEvents
        com.arisefree.data.model.AchievementType.BODY_WEIGHT_GOAL, com.arisefree.data.model.AchievementType.BODY_FAT_GOAL -> Icons.Default.MonitorWeight
        com.arisefree.data.model.AchievementType.PROGRAM_COMPLETION -> Icons.Default.CheckCircle
        com.arisefree.data.model.AchievementType.CUSTOM_WORKOUT_CREATED -> Icons.Default.Create
        com.arisefree.data.model.AchievementType.EXERCISE_VARIETY -> Icons.Default.FitnessCenter
        com.arisefree.data.model.AchievementType.EARLY_BIRD -> Icons.Default.WbSunny
        com.arisefree.data.model.AchievementType.NIGHT_OWL -> Icons.Default.Nightlight
        com.arisefree.data.model.AchievementType.WEEKEND_WARRIOR -> Icons.Default.Weekend
        com.arisefree.data.model.AchievementType.CONSISTENCY_KING -> Icons.Default.Star
    }
}

@Composable
fun AccountActionsSection() {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Account", style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            ActionRow(icon = Icons.Default.Download, label = "Export Data", description = "Download your workout data")
            ActionRow(icon = Icons.Default.Backup, label = "Backup & Restore", description = "Backup to local storage")
            ActionRow(icon = Icons.Default.PrivacyTip, label = "Privacy Policy", description = "Read our privacy policy")
            ActionRow(icon = Icons.Default.Info, label = "About Arise Free", description = "Version 1.0.0")
        }
    }
}

@Composable
fun ActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, description: String) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp).padding(end = 16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = Typography.bodyMedium)
            Text(description, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ArrowForward, contentDescription = "Navigate", tint = colorScheme.onSurfaceVariant)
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

data class ProfileStats(
    val totalWorkouts: Int = 0,
    val totalHours: Double = 0.0,
    val totalVolume: Double = 0.0,
    val currentStreak: Int = 0
)