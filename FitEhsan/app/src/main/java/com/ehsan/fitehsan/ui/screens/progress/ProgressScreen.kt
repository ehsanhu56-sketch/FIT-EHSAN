package com.ehsan.fitehsan.ui.screens.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.WeightEntry
import com.ehsan.fitehsan.domain.model.WorkoutSession
import com.ehsan.fitehsan.domain.usecase.ProgressStats
import com.ehsan.fitehsan.ui.components.BottomBarClearance
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassStepper
import com.ehsan.fitehsan.ui.components.Reveal
import com.ehsan.fitehsan.ui.components.ScreenHeader
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.components.StatTile
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.White
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val sessionDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm")

@Composable
fun ProgressScreen(
    stats: ProgressStats,
    sessions: List<WorkoutSession>,
    weights: List<WeightEntry>,
    onAddWeight: (Float) -> Unit
) {
    var logWeight by rememberSaveable { mutableFloatStateOf(weights.lastOrNull()?.weightKg ?: 70f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = BottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenHeader("Progress", "Your consistency, at a glance") }

        item {
            Reveal(0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("${stats.totalWorkouts}", "Workouts", Modifier.weight(1f))
                    StatTile("${stats.totalMinutes}", "Minutes", Modifier.weight(1f))
                    StatTile("${stats.totalCalories}", "kcal", Modifier.weight(1f))
                }
            }
        }

        item {
            Reveal(80) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("${stats.currentStreak}", "Day streak", Modifier.weight(1f))
                    StatTile("${stats.longestStreak}", "Best streak", Modifier.weight(1f))
                    StatTile("${stats.workoutsThisWeek}", "This week", Modifier.weight(1f))
                }
            }
        }

        item {
            Reveal(160) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    strong = true,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    SectionHeader("Body weight")
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            weights.lastOrNull()?.let { "%.1f".format(it.weightKg) } ?: "—",
                            style = MaterialTheme.typography.displayMedium,
                            color = White
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "kg",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink300,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    stats.weightChangeKg?.let { change ->
                        Text(
                            "%+.1f kg since you started".format(change),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink300
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    if (weights.size >= 2) {
                        WeightChart(weights.map { it.weightKg })
                    } else {
                        Text(
                            "Log your weight on a few different days to see your trend.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink300
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    GlassStepper(
                        label = "Log weight",
                        valueText = "%.1f kg".format(logWeight),
                        onMinus = { logWeight = (logWeight - 0.5f).coerceAtLeast(30f) },
                        onPlus = { logWeight = (logWeight + 0.5f).coerceAtMost(250f) }
                    )
                    Spacer(Modifier.height(12.dp))
                    GlassButton(
                        text = "Save weight",
                        onClick = { onAddWeight(logWeight) },
                        modifier = Modifier.fillMaxWidth(),
                        filled = false
                    )
                }
            }
        }

        item { SectionHeader("Recent workouts") }

        if (sessions.isEmpty()) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(
                        "No workouts logged yet. Finish your first session and it will show up here.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink300
                    )
                }
            }
        } else {
            items(sessions.take(15), key = { it.id }) { session ->
                SessionRow(session)
            }
        }
    }
}

@Composable
private fun SessionRow(session: WorkoutSession) {
    val whenText = Instant.ofEpochMilli(session.startedAt)
        .atZone(ZoneId.systemDefault())
        .format(sessionDateFormat)
    GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(session.title, style = MaterialTheme.typography.titleMedium, color = White)
                Text(whenText, style = MaterialTheme.typography.bodySmall, color = Ink300)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${session.durationSeconds / 60} min · ${session.caloriesBurned} kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = White
                )
                Text(
                    "${session.exercisesCompleted}/${session.totalExercises} exercises",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink300
                )
            }
        }
    }
}

@Composable
private fun WeightChart(values: List<Float>, modifier: Modifier = Modifier) {
    val data = values.takeLast(14)
    Canvas(
        modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        if (data.size < 2) return@Canvas
        val pad = 10.dp.toPx()
        val minV = data.min()
        val maxV = data.max()
        val range = (maxV - minV).coerceAtLeast(0.5f)
        val w = size.width - pad * 2
        val h = size.height - pad * 2

        fun x(i: Int) = pad + w * i / (data.size - 1)
        fun y(v: Float) = pad + h * (1f - (v - minV) / range)

        val line = Path()
        data.forEachIndexed { i, v ->
            if (i == 0) line.moveTo(x(i), y(v)) else line.lineTo(x(i), y(v))
        }

        val area = Path()
        data.forEachIndexed { i, v ->
            if (i == 0) area.moveTo(x(i), y(v)) else area.lineTo(x(i), y(v))
        }
        area.lineTo(x(data.size - 1), size.height)
        area.lineTo(x(0), size.height)
        area.close()

        drawPath(area, Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color.Transparent)))
        drawPath(
            line,
            color = White,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        data.forEachIndexed { i, v ->
            drawCircle(White, radius = 4.dp.toPx(), center = Offset(x(i), y(v)))
        }
    }
}
