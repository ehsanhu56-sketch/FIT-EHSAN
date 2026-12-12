package com.ehsan.fitehsan.ui.screens.plans

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.WorkoutDay
import com.ehsan.fitehsan.domain.model.WorkoutPlan
import com.ehsan.fitehsan.ui.components.BottomBarClearance
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.Reveal
import com.ehsan.fitehsan.ui.components.ScreenHeader
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.components.prescription
import com.ehsan.fitehsan.ui.theme.Black
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.Ink500
import com.ehsan.fitehsan.ui.theme.White
import java.time.LocalDate

@Composable
fun PlansScreen(
    plan: WorkoutPlan?,
    exercises: List<Exercise>,
    onStartWorkout: (Int) -> Unit,
    onOpenExercise: (Int) -> Unit
) {
    val todayNumber = remember { LocalDate.now().dayOfWeek.value }
    var selected by rememberSaveable { mutableIntStateOf(todayNumber) }
    val byId = remember(exercises) { exercises.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = BottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "Your plan",
                subtitle = plan?.name ?: "Building your plan…"
            )
        }

        if (plan == null) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(
                        "Your personalised plan will appear here in a moment.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink300
                    )
                }
            }
        } else {
            item { Reveal(0) { SummaryCard(plan) } }
            item {
                Reveal(100) {
                    DaySelector(plan, selected, todayNumber) { selected = it }
                }
            }
            item {
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
                    label = "planDay"
                ) { dayNumber ->
                    plan.days.firstOrNull { it.dayNumber == dayNumber }?.let { day ->
                        DayDetail(day, byId, onStartWorkout, onOpenExercise)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(plan: WorkoutPlan) {
    val average = plan.trainingDays.map { it.estimatedMinutes }
        .takeIf { it.isNotEmpty() }?.average()?.toInt()

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        strong = true,
        contentPadding = PaddingValues(20.dp)
    ) {
        SectionHeader("Overview")
        Spacer(Modifier.height(6.dp))
        Text(
            "${plan.daysPerWeek} training days per week",
            style = MaterialTheme.typography.headlineSmall,
            color = White
        )
        Spacer(Modifier.height(4.dp))
        Text(
            plan.goal.blurb,
            style = MaterialTheme.typography.bodyMedium,
            color = Ink300
        )
        Spacer(Modifier.height(10.dp))
        Text(
            buildString {
                append(plan.level.label)
                if (average != null) append(" · about $average min per session")
            },
            style = MaterialTheme.typography.labelLarge,
            color = White
        )
    }
}

@Composable
private fun DaySelector(
    plan: WorkoutPlan,
    selected: Int,
    todayNumber: Int,
    onSelect: (Int) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(plan.days, key = { it.dayNumber }) { day ->
            DayPill(
                day = day,
                selected = day.dayNumber == selected,
                isToday = day.dayNumber == todayNumber,
                onClick = { onSelect(day.dayNumber) }
            )
        }
    }
}

@Composable
private fun DayPill(day: WorkoutDay, selected: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        if (selected) White else Color(0x1FFFFFFF), tween(220), label = "pillBg"
    )
    val fg by animateColorAsState(
        if (selected) Black else White, tween(220), label = "pillFg"
    )
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(
                1.dp,
                if (isToday && !selected) White.copy(alpha = 0.6f) else Color(0x26FFFFFF),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(day.dayName.take(3), style = MaterialTheme.typography.labelLarge, color = fg)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (day.isRest) fg.copy(alpha = 0.25f) else fg)
        )
    }
}

@Composable
private fun DayDetail(
    day: WorkoutDay,
    byId: Map<Int, Exercise>,
    onStart: (Int) -> Unit,
    onOpenExercise: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            strong = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            SectionHeader(day.dayName)
            Spacer(Modifier.height(6.dp))
            Text(day.title, style = MaterialTheme.typography.headlineMedium, color = White)
            Text(
                if (day.isRest) day.focus else "${day.focus} · ${day.estimatedMinutes} min",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink300
            )
            if (!day.isRest) {
                Spacer(Modifier.height(16.dp))
                GlassButton("Start workout", { onStart(day.dayNumber) }, Modifier.fillMaxWidth())
            }
        }

        if (day.isRest) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text(
                    "Light walking, stretching and good sleep keep you progressing.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink300
                )
            }
        }

        day.exercises.forEachIndexed { index, planned ->
            val exercise = byId[planned.exerciseId] ?: return@forEachIndexed
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenExercise(exercise.id) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x26FFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, style = MaterialTheme.typography.titleMedium, color = White)
                        Text(
                            "${exercise.muscleGroup.label} · ${planned.prescription()} · rest ${planned.restSeconds}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = Ink300
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Ink500)
                }
            }
        }
    }
}
