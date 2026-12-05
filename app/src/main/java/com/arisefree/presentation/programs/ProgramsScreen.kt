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
import androidx.compose.material3.icons.filled.ArrowForward
import androidx.compose.material3.icons.filled.FilterList
import androidx.compose.material3.icons.filled.FitnessCenter
import androidx.compose.material3.icons.filled.Search
import androidx.compose.material3.icons.filled.Sort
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
import com.arisefree.data.model.Program
import com.arisefree.data.model.ProgramCategory
import com.arisefree.data.model.Difficulty
import com.arisefree.data.repository.ProgramRepository
import com.arisefree.presentation.theme.AriseFreeTheme
import com.arisefree.presentation.theme.Typography
import com.arisefree.presentation.viewmodel.ProgramsViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Composable
fun ProgramsScreen(
    onProgramClick: (String) -> Unit,
    onWorkoutClick: (String) -> Unit
) {
    val viewModel: ProgramsViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Programs", style = Typography.titleLarge) },
            actions = {
                IconButton(onClick = { /* Show filter dialog */ }) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filter")
                }
                IconButton(onClick = { /* Show sort dialog */ }) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort")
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
            placeholder = { Text("Search programs...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") }
        )

        // Filter Chips
        FilterChipsRow(
            selectedCategory = uiState.selectedCategory,
            onCategoryChange = { viewModel.setCategory(it) },
            selectedDifficulty = uiState.selectedDifficulty,
            onDifficultyChange = { viewModel.setDifficulty(it) }
        )

        // Programs List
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
            } else if (uiState.filteredPrograms.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = "No programs", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No programs found", style = Typography.titleMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Try adjusting your filters", style = Typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredPrograms) { program ->
                        ProgramListItem(
                            program = program,
                            onClick = { onProgramClick(program.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    selectedCategory: ProgramCategory?,
    onCategoryChange: (ProgramCategory?) -> Unit,
    selectedDifficulty: Difficulty?,
    onDifficultyChange: (Difficulty?) -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Category filter
        item {
            androidx.compose.material3.FilterChip(
                selected = selectedCategory != null,
                onClick = { onCategoryChange(if (selectedCategory != null) null else ProgramCategory.STRENGTH) },
                label = { Text(selectedCategory?.displayName ?: "All Categories") },
                leadingIcon = { if (selectedCategory != null) Icon(Icons.Default.Check, contentDescription = "Selected") },
                colors = androidx.compose.material3.FilterChipDefaults.colors(
                    selectedContainerColor = colorScheme.primaryContainer,
                    selectedContentColor = colorScheme.onPrimaryContainer
                )
            )
        }
        // Difficulty filter
        item {
            androidx.compose.material3.FilterChip(
                selected = selectedDifficulty != null,
                onClick = { onDifficultyChange(if (selectedDifficulty != null) null else Difficulty.BEGINNER) },
                label = { Text(selectedDifficulty?.displayName ?: "All Levels") },
                leadingIcon = { if (selectedDifficulty != null) Icon(Icons.Default.Check, contentDescription = "Selected") },
                colors = androidx.compose.material3.FilterChipDefaults.colors(
                    selectedContainerColor = colorScheme.secondaryContainer,
                    selectedContentColor = colorScheme.onSecondaryContainer
                )
            )
        }
    }
}

@Composable
fun ProgramListItem(
    program: Program,
    onClick: () -> Unit
) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(colorScheme.surfaceVariant)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = program.name, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(program.name, style = Typography.titleMedium, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Text(program.description, style = Typography.bodySmall, color = colorScheme.onSurfaceVariant, maxLines = 2, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoChip(icon = Icons.Default.CalendarMonth, text = "${program.durationWeeks} weeks")
                    InfoChip(icon = Icons.Default.Event, text = "${program.daysPerWeek} days/week")
                    InfoChip(icon = Icons.Default.Whatshot, text = program.difficulty.displayName)
                }
            }
            Icon(Icons.Default.ArrowForward, contentDescription = "Navigate", tint = colorScheme.onSurfaceVariant)
        }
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
        Icon(icon, contentDescription = text, tint = colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp, end = 4.dp).size(14.dp))
        Text(text, style = Typography.labelSmall, color = colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
    }
}