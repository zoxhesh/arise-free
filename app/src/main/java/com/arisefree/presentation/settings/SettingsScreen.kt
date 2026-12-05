package com.arisefree.presentation.settings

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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowForward
import androidx.compose.material3.icons.filled.BrightnessAuto
import androidx.compose.material3.icons.filled.DarkMode
import androidx.compose.material3.icons.filled.Download
import androidx.compose.material3.icons.filled.LightMode
import androidx.compose.material3.icons.filled.LineWeight
import androidx.compose.material3.icons.filled.Notifications
import androidx.compose.material3.icons.filled.Person
import androidx.compose.material3.icons.filled.Scale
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
import com.arisefree.data.model.ThemePreference
import com.arisefree.data.model.UnitSystem
import com.arisefree.data.model.UserProfile
import com.arisefree.data.repository.ProfileRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val viewModel: SettingsViewModel = hiltViewModel()
    val navController = navController()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Settings", style = Typography.titleLarge) },
            navigationIcon = {
                androidx.compose.material3.IconButton(onClick = { navController.popBackStack() }) {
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                    // Units
                    item { SettingsSection(title = "Units", icon = Icons.Default.Scale) {
                        SettingRow(
                            label = "Measurement System",
                            description = "Choose between metric and imperial",
                            trailing = {
                                androidx.compose.material3.SegmentedButton(
                                    selected = { uiState.profile?.preferredUnits == UnitSystem.METRIC },
                                    onClick = { viewModel.setUnits(UnitSystem.METRIC) }
                                ) { Text("Metric") }
                                androidx.compose.material3.SegmentedButton(
                                    selected = { uiState.profile?.preferredUnits == UnitSystem.IMPERIAL },
                                    onClick = { viewModel.setUnits(UnitSystem.IMPERIAL) }
                                ) { Text("Imperial") }
                            }
                        )
                    }}

                    // Theme
                    item { SettingsSection(title = "Appearance", icon = Icons.Default.DarkMode) {
                        SettingRow(
                            label = "Theme",
                            description = "Light, dark, or system default",
                            trailing = {
                                androidx.compose.material3.SegmentedButton(
                                    selected = { uiState.profile?.theme == ThemePreference.LIGHT },
                                    onClick = { viewModel.setTheme(ThemePreference.LIGHT) }
                                ) { Icon(Icons.Default.LightMode, contentDescription = "Light") }
                                androidx.compose.material3.SegmentedButton(
                                    selected = { uiState.profile?.theme == ThemePreference.DARK },
                                    onClick = { viewModel.setTheme(ThemePreference.DARK) }
                                ) { Icon(Icons.Default.DarkMode, contentDescription = "Dark") }
                                androidx.compose.material3.SegmentedButton(
                                    selected = { uiState.profile?.theme == ThemePreference.SYSTEM },
                                    onClick = { viewModel.setTheme(ThemePreference.SYSTEM) }
                                ) { Icon(Icons.Default.BrightnessAuto, contentDescription = "System") }
                            }
                        )
                    }}

                    // Notifications
                    item { SettingsSection(title = "Notifications", icon = Icons.Default.Notifications) {
                        SettingRow(
                            label = "Workout Reminders",
                            description = "Get reminded to workout",
                            trailing = {
                                Switch(
                                    checked = uiState.profile?.workoutRemindersEnabled ?: true,
                                    onCheckedChange = { viewModel.setWorkoutReminders(it) }
                                )
                            }
                        )
                        uiState.profile?.workoutRemindersEnabled?.let { enabled ->
                            if (enabled) {
                                SettingRow(
                                    label = "Reminder Time",
                                    description = "When to send workout reminders",
                                    trailing = {
                                        Text(uiState.profile?.workoutReminderTime ?: "18:00", style = Typography.bodyMedium)
                                    }
                                )
                            }
                        }
                    }}

                    // Data
                    item { SettingsSection(title = "Data & Privacy", icon = Icons.Default.Download) {
                        ActionRow(
                            icon = Icons.Default.Download,
                            label = "Export Data",
                            description = "Download all your data as JSON",
                            onClick = { viewModel.exportData() }
                        )
                        ActionRow(
                            icon = Icons.Default.Backup,
                            label = "Backup & Restore",
                            description = "Backup to local storage",
                            onClick = { /* Nav to backup */ }
                        )
                        ActionRow(
                            icon = Icons.Default.PrivacyTip,
                            label = "Privacy Policy",
                            description = "Read our privacy policy",
                            onClick = { /* Open privacy policy */ }
                        )
                    }}

                    // About
                    item { SettingsSection(title = "About", icon = Icons.Default.Person) {
                        SettingRow(
                            label = "Version",
                            description = "Current app version",
                            trailing = { Text("1.0.0", style = Typography.bodyMedium) }
                        )
                        ActionRow(
                            icon = Icons.Default.Code,
                            label = "Open Source",
                            description = "View source code on GitHub",
                            onClick = { /* Open GitHub */ }
                        )
                        ActionRow(
                            icon = Icons.Default.BugReport,
                            label = "Report Issue",
                            description = "Report a bug or request a feature",
                            onClick = { /* Open issues */ }
                        )
                    }}
                }
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = title, tint = colorScheme.primary, modifier = Modifier.size(24.dp).padding(end = 12.dp))
                Text(title, style = Typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun SettingRow(
    label: String,
    description: String,
    trailing: @Composable () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = Typography.bodyMedium)
            Text(description, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

@Composable
fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp).padding(end = 16.dp))
        Column(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(end = 16.dp)
        ) {
            Text(label, style = Typography.bodyMedium)
            Text(description, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ArrowForward, contentDescription = "Navigate", tint = colorScheme.onSurfaceVariant)
    }.also { row ->
        // Add click listener via modifier
        androidx.compose.foundation.gestures.clickable(row, onClick = onClick)
    }
}