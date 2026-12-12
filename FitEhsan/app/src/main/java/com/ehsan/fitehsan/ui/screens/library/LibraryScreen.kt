package com.ehsan.fitehsan.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.Equipment
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.MuscleGroup
import com.ehsan.fitehsan.ui.components.BottomBarClearance
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassChip
import com.ehsan.fitehsan.ui.components.GlassTextField
import com.ehsan.fitehsan.ui.components.ScreenHeader
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.Ink500
import com.ehsan.fitehsan.ui.theme.White

@Composable
fun LibraryScreen(
    exercises: List<Exercise>,
    onOpenExercise: (Int) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var groupIndex by rememberSaveable { mutableIntStateOf(-1) }
    var equipmentIndex by rememberSaveable { mutableIntStateOf(-1) }

    val groups = MuscleGroup.entries
    val equipmentList = Equipment.entries

    val filtered = remember(exercises, query, groupIndex, equipmentIndex) {
        exercises.filter { ex ->
            (groupIndex < 0 || ex.muscleGroup == groups[groupIndex]) &&
                (equipmentIndex < 0 || ex.equipment == equipmentList[equipmentIndex]) &&
                (query.isBlank() || ex.name.contains(query.trim(), ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = BottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = "Exercise library",
                subtitle = "${exercises.size} exercises, all available offline"
            )
        }
        item {
            GlassTextField(
                value = query,
                onValueChange = { query = it },
                label = "Search exercises"
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassChip("All muscles", selected = groupIndex < 0, onClick = { groupIndex = -1 })
                }
                itemsIndexed(groups) { index, group ->
                    GlassChip(group.label, selected = groupIndex == index, onClick = { groupIndex = index })
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassChip("Any equipment", selected = equipmentIndex < 0, onClick = { equipmentIndex = -1 })
                }
                itemsIndexed(equipmentList) { index, equipment ->
                    GlassChip(equipment.label, selected = equipmentIndex == index, onClick = { equipmentIndex = index })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(
                        if (exercises.isEmpty()) "Loading the library…" else "No exercises match your filters.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink300
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { exercise ->
            ExerciseRow(exercise) { onOpenExercise(exercise.id) }
        }
    }
}

@Composable
private fun ExerciseRow(exercise: Exercise, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0x26FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, color = White)
                Text(
                    "${exercise.muscleGroup.label} · ${exercise.equipment.label} · ${exercise.difficulty.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink300
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Ink500)
        }
    }
}
