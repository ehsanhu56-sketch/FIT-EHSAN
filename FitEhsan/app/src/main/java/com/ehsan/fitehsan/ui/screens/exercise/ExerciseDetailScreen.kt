package com.ehsan.fitehsan.ui.screens.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.ExerciseType
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassTopBar
import com.ehsan.fitehsan.ui.components.Reveal
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.components.StatTile
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.White

@Composable
fun ExerciseDetailScreen(
    exercise: Exercise?,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        GlassTopBar(title = exercise?.name ?: "Exercise", onBack = onBack)

        if (exercise == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Loading exercise…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink300
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Reveal(0) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Pill(exercise.muscleGroup.label)
                        Pill(exercise.equipment.label)
                        Pill(exercise.difficulty.label)
                        Pill(if (exercise.type == ExerciseType.TIME) "Timed" else "Reps")
                    }
                }

                Reveal(80) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        strong = true,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        SectionHeader("About")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            exercise.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = White
                        )
                    }
                }

                Reveal(160) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            value = "~${exercise.caloriesPerMinute.toInt()}",
                            label = "kcal per minute",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = if (exercise.type == ExerciseType.TIME) "Timed" else "Reps",
                            label = "Format",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Reveal(240) {
                    GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                        SectionHeader("How to do it")
                        Spacer(Modifier.height(12.dp))
                        exercise.steps.forEachIndexed { index, step ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x26FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = White
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    step,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = White,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Reveal(320) {
                    GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                        SectionHeader("Coach tip")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            exercise.tips,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Ink300
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Pill(text: String) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .clip(shape)
            .background(Color(0x1FFFFFFF))
            .border(1.dp, Color(0x33FFFFFF), shape)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = White, maxLines = 1)
    }
}
