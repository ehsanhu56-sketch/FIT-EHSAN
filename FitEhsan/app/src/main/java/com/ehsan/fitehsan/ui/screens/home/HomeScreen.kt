package com.ehsan.fitehsan.ui.screens.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.domain.model.WorkoutDay
import com.ehsan.fitehsan.domain.model.WorkoutPlan
import com.ehsan.fitehsan.domain.usecase.DayActivity
import com.ehsan.fitehsan.domain.usecase.ProgressCalculator
import com.ehsan.fitehsan.domain.usecase.ProgressStats
import com.ehsan.fitehsan.ui.components.BottomBarClearance
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassProgressBar
import com.ehsan.fitehsan.ui.components.Reveal
import com.ehsan.fitehsan.ui.components.ScreenHeader
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.components.StatTile
import com.ehsan.fitehsan.ui.components.prescription
import com.ehsan.fitehsan.ui.theme.Black
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.Ink500
import com.ehsan.fitehsan.ui.theme.White
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.format.TextStyle as DayTextStyle

@Composable
fun HomeScreen(
    profile: UserProfile,
    plan: WorkoutPlan?,
    exercises: List<Exercise>,
    stats: ProgressStats,
    onStartWorkout: (Int) -> Unit,
    onOpenPlans: () -> Unit
) {
    val today = remember { LocalDate.now() }
    val todayNumber = today.dayOfWeek.value
    val todayPlan = plan?.days?.firstOrNull { it.dayNumber == todayNumber }
    val byId = remember(exercises) { exercises.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = BottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Reveal(0) {
                ScreenHeader(
                    title = "${greeting()}, ${profile.name}",
                    subtitle = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))
                )
            }
        }
        item { Reveal(80) { TodayCard(todayPlan, byId, onStartWorkout, onOpenPlans) } }
        item { Reveal(160) { WeekStrip(plan, todayNumber) } }
        item { Reveal(240) { WeeklyGoalCard(stats.workoutsThisWeek, profile.daysPerWeek) } }
        item { Reveal(320) { StatsRow(stats) } }
        item { Reveal(400) { ActivityCard(stats.last7Days) } }
    }
}

private fun greeting(): String {
    val hour = LocalTime.now().hour
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun TodayCard(
    day: WorkoutDay?,
    byId: Map<Int, Exercise>,
    onStart: (Int) -> Unit,
    onOpenPlans: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        strong = true,
        contentPadding = PaddingValues(20.dp)
    ) {
        SectionHeader("Today")
        Spacer(Modifier.height(6.dp))
        when {
            day == null -> {
                Text("Building your plan…", style = MaterialTheme.typography.headlineMedium, color = White)
                Text(
                    "Your personalised workouts will appear here in a moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink300
                )
            }

            day.isRest -> {
                Text("Rest day", style = MaterialTheme.typography.headlineMedium, color = White)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Recovery is where progress happens. Stretch, walk and sleep well.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink300
                )
                Spacer(Modifier.height(16.dp))
                GlassButton("See weekly plan", onOpenPlans, Modifier.fillMaxWidth(), filled = false)
            }

            else -> {
                Text(day.title, style = MaterialTheme.typography.headlineMedium, color = White)
                Text(
                    "${day.focus} · ${day.exercises.size} exercises · ${day.estimatedMinutes} min",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink300
                )
                Spacer(Modifier.height(12.dp))
                day.exercises.take(4).forEach { planned ->
                    val exercise = byId[planned.exerciseId]
                    if (exercise != null) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Text(
                                exercise.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                planned.prescription(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Ink300
                            )
                        }
                    }
                }
                if (day.exercises.size > 4) {
                    Text(
                        "+${day.exercises.size - 4} more",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink500
                    )
                }
                Spacer(Modifier.height(16.dp))
                GlassButton("Start workout", { onStart(day.dayNumber) }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun WeekStrip(plan: WorkoutPlan?, todayNumber: Int) {
    val letters = listOf("M", "T", "W", "T", "F", "S", "S")
    GlassCard(Modifier.fillMaxWidth()) {
        SectionHeader("This week")
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..7).forEach { n ->
                val training = plan?.days?.firstOrNull { it.dayNumber == n }?.isRest == false
                val isToday = n == todayNumber
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isToday -> White
                                    training -> Color(0x33FFFFFF)
                                    else -> Color.Transparent
                                }
                            )
                            .border(
                                1.dp,
                                if (training || isToday) Color.Transparent else Color(0x26FFFFFF),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            letters[n - 1],
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                isToday -> Black
                                training -> White
                                else -> Ink500
                            }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (training) White else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyGoalCard(done: Int, target: Int) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Weekly goal",
                style = MaterialTheme.typography.titleMedium,
                color = White,
                modifier = Modifier.weight(1f)
            )
            Text("$done / $target", style = MaterialTheme.typography.titleMedium, color = White)
        }
        Spacer(Modifier.height(12.dp))
        GlassProgressBar(ProgressCalculator.weeklyGoalProgress(done, target))
        Spacer(Modifier.height(8.dp))
        Text(
            if (done >= target) "Goal reached. Great week."
            else "${target - done} more to go this week.",
            style = MaterialTheme.typography.bodyMedium,
            color = Ink300
        )
    }
}

@Composable
private fun StatsRow(stats: ProgressStats) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatTile("${stats.currentStreak}", "Day streak", Modifier.weight(1f))
        StatTile("${stats.totalWorkouts}", "Workouts", Modifier.weight(1f))
        StatTile("${stats.totalCalories}", "kcal burned", Modifier.weight(1f))
    }
}

@Composable
private fun ActivityCard(days: List<DayActivity>) {
    val maxMinutes = (days.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(1)
    GlassCard(Modifier.fillMaxWidth()) {
        SectionHeader("Last 7 days")
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(110.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { day ->
                val target = if (day.minutes == 0) 4.dp
                else maxOf(8.dp, 72.dp * (day.minutes.toFloat() / maxMinutes))
                val barHeight by animateDpAsState(target, tween(700), label = "bar")
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (day.minutes == 0) Color(0x26FFFFFF) else White)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        day.date.dayOfWeek.getDisplayName(DayTextStyle.NARROW, Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink300
                    )
                }
            }
        }
    }
}
