package com.ehsan.fitehsan.ui.screens.workout

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.PlannedExercise
import com.ehsan.fitehsan.domain.model.WorkoutDay
import com.ehsan.fitehsan.domain.model.WorkoutSession
import com.ehsan.fitehsan.domain.usecase.ProgressCalculator
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassProgressBar
import com.ehsan.fitehsan.ui.components.GlassTopBar
import com.ehsan.fitehsan.ui.components.RoundIconButton
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.components.formatClock
import com.ehsan.fitehsan.ui.components.prescription
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.Ink800
import com.ehsan.fitehsan.ui.theme.White
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class Phase { PREVIEW, WORK, REST, DONE }

private data class WorkoutStep(
    val exercise: Exercise,
    val planned: PlannedExercise,
    val exerciseOrder: Int,
    val setNumber: Int,
    val totalSets: Int
)

private fun buildSteps(day: WorkoutDay, library: List<Exercise>): List<WorkoutStep> {
    val byId = library.associateBy { it.id }
    val out = mutableListOf<WorkoutStep>()
    day.exercises.forEachIndexed { order, planned ->
        val exercise = byId[planned.exerciseId] ?: return@forEachIndexed
        for (set in 1..planned.sets) {
            out += WorkoutStep(exercise, planned, order, set, planned.sets)
        }
    }
    return out
}

@Composable
fun WorkoutScreen(
    day: WorkoutDay?,
    exercises: List<Exercise>,
    weightKg: Float,
    onFinish: (WorkoutSession) -> Unit,
    onExit: () -> Unit
) {
    val steps = remember(day, exercises) {
        if (day == null) emptyList() else buildSteps(day, exercises)
    }
    if (day == null || steps.isEmpty()) {
        Column(Modifier.fillMaxSize()) {
            GlassTopBar(title = "Workout", onBack = onExit)
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "This workout isn't available yet. Go back and try again.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink300,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        ActiveWorkout(day, steps, weightKg, onFinish, onExit)
    }
}

@Composable
private fun ActiveWorkout(
    day: WorkoutDay,
    steps: List<WorkoutStep>,
    weightKg: Float,
    onFinish: (WorkoutSession) -> Unit,
    onExit: () -> Unit
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var phase by rememberSaveable { mutableStateOf(Phase.PREVIEW) }
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var completedSteps by rememberSaveable { mutableIntStateOf(0) }
    var remaining by rememberSaveable { mutableIntStateOf(0) }
    var phaseTotal by rememberSaveable { mutableIntStateOf(0) }
    var elapsed by rememberSaveable { mutableIntStateOf(0) }
    var calories by rememberSaveable { mutableFloatStateOf(0f) }
    var startedAt by rememberSaveable { mutableLongStateOf(0L) }
    var userPaused by rememberSaveable { mutableStateOf(false) }
    var showExit by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }

    val paused = userPaused || showExit
    val lastIndex = steps.lastIndex
    val current = steps[stepIndex.coerceIn(0, lastIndex)]

    val lastIndexByExercise = remember(steps) {
        steps.indices.groupBy { steps[it].exerciseOrder }.mapValues { it.value.last() }
    }
    val exerciseCount = lastIndexByExercise.size
    val doneExercises = lastIndexByExercise.values.count { it < completedSteps }

    fun buzz() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun enterWork(index: Int) {
        stepIndex = index
        val planned = steps[index].planned
        phase = Phase.WORK
        phaseTotal = if (planned.isTimed) planned.target else 0
        remaining = phaseTotal
    }

    fun completeSet() {
        val step = steps[stepIndex.coerceIn(0, lastIndex)]
        val workSeconds = if (step.planned.isTimed) step.planned.target else step.planned.target * 3
        calories += ProgressCalculator.caloriesFor(step.exercise.caloriesPerMinute, workSeconds, weightKg)
        completedSteps = stepIndex + 1
        buzz()
        when {
            stepIndex >= lastIndex -> phase = Phase.DONE
            step.planned.restSeconds <= 0 -> enterWork(stepIndex + 1)
            else -> {
                phase = Phase.REST
                phaseTotal = step.planned.restSeconds
                remaining = phaseTotal
            }
        }
    }

    fun finishRest() {
        buzz()
        enterWork((stepIndex + 1).coerceAtMost(lastIndex))
    }

    fun saveAndFinish() {
        if (saved) return
        saved = true
        onFinish(
            WorkoutSession(
                title = day.title,
                startedAt = if (startedAt > 0L) startedAt else System.currentTimeMillis() - elapsed * 1000L,
                durationSeconds = elapsed.coerceAtLeast(1),
                caloriesBurned = calories.roundToInt(),
                exercisesCompleted = doneExercises,
                totalExercises = exerciseCount
            )
        )
    }

    LaunchedEffect(phase, stepIndex, paused) {
        if (paused) return@LaunchedEffect
        if (phase != Phase.WORK && phase != Phase.REST) return@LaunchedEffect
        while (true) {
            delay(1000)
            elapsed++
            if (phase == Phase.WORK) {
                if (steps[stepIndex.coerceIn(0, lastIndex)].planned.isTimed) {
                    remaining--
                    if (remaining <= 0) {
                        completeSet()
                        return@LaunchedEffect
                    }
                }
            } else {
                remaining--
                if (remaining <= 0) {
                    finishRest()
                    return@LaunchedEffect
                }
            }
        }
    }

    BackHandler(enabled = phase == Phase.WORK || phase == Phase.REST) { showExit = true }
    BackHandler(enabled = phase == Phase.DONE && !saved) { saveAndFinish() }

    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            containerColor = Ink800,
            titleContentColor = White,
            textContentColor = Ink300,
            title = { Text("End workout?") },
            text = {
                Text(
                    if (completedSteps > 0) "You've finished $completedSteps of ${steps.size} sets. Save your progress?"
                    else "Nothing has been logged yet."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExit = false
                    if (completedSteps > 0) phase = Phase.DONE else onExit()
                }) {
                    Text(if (completedSteps > 0) "Finish & save" else "Leave", color = White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExit = false }) {
                    Text("Keep going", color = Ink300)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close workout",
                onClick = {
                    if (phase == Phase.WORK || phase == Phase.REST) showExit = true else onExit()
                }
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    day.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (phase != Phase.PREVIEW) {
                    Text(
                        if (userPaused) "Paused · ${formatClock(elapsed)}" else formatClock(elapsed),
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink300
                    )
                }
            }
            if (phase == Phase.WORK || phase == Phase.REST) {
                RoundIconButton(
                    icon = if (userPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (userPaused) "Resume" else "Pause",
                    onClick = { userPaused = !userPaused }
                )
            } else {
                Spacer(Modifier.size(40.dp))
            }
        }

        if (phase == Phase.WORK || phase == Phase.REST) {
            Spacer(Modifier.height(14.dp))
            GlassProgressBar(completedSteps.toFloat() / steps.size)
        }
        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = phase,
            modifier = Modifier.weight(1f),
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
            label = "workoutPhase"
        ) { screen ->
            when (screen) {
                Phase.PREVIEW -> Column(Modifier.fillMaxSize()) {
                    Text("Ready?", style = MaterialTheme.typography.displaySmall, color = White)
                    Text(
                        "$exerciseCount exercises · ${steps.size} sets · about ${day.estimatedMinutes} min",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink300
                    )
                    Spacer(Modifier.height(16.dp))
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        steps.distinctBy { it.exerciseOrder }.forEachIndexed { index, step ->
                            GlassCard(Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x26FFFFFF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = White)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        step.exercise.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        step.planned.prescription(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Ink300
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GlassButton(
                        text = "Start workout",
                        onClick = {
                            startedAt = System.currentTimeMillis()
                            enterWork(0)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.PlayArrow
                    )
                }

                Phase.WORK -> Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SectionHeader("Set ${current.setNumber} of ${current.totalSets}")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        current.exercise.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        current.exercise.muscleGroup.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink300
                    )
                    Spacer(Modifier.weight(1f))
                    if (current.planned.isTimed) {
                        TimerRing(
                            progress = remaining.toFloat() / phaseTotal.coerceAtLeast(1),
                            big = formatClock(remaining),
                            small = "seconds"
                        )
                    } else {
                        TimerRing(progress = 1f, big = "${current.planned.target}", small = "reps")
                    }
                    Spacer(Modifier.weight(1f))
                    GlassCard(Modifier.fillMaxWidth()) {
                        SectionHeader("Tip")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            current.exercise.tips,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink300
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    GlassButton(
                        text = if (stepIndex >= lastIndex) "Finish workout" else "Complete set",
                        onClick = { completeSet() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Phase.REST -> {
                    val next = steps[(stepIndex + 1).coerceAtMost(lastIndex)]
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(1f))
                        SectionHeader("Rest")
                        Spacer(Modifier.height(16.dp))
                        TimerRing(
                            progress = remaining.toFloat() / phaseTotal.coerceAtLeast(1),
                            big = formatClock(remaining),
                            small = "recover"
                        )
                        Spacer(Modifier.weight(1f))
                        GlassCard(Modifier.fillMaxWidth()) {
                            SectionHeader("Up next")
                            Spacer(Modifier.height(4.dp))
                            Text(
                                next.exercise.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = White
                            )
                            Text(
                                "Set ${next.setNumber} of ${next.totalSets} · ${next.planned.prescription()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink300
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlassButton(
                                text = "+15 s",
                                onClick = {
                                    remaining += 15
                                    phaseTotal += 15
                                },
                                modifier = Modifier.weight(1f),
                                filled = false
                            )
                            GlassButton(
                                text = "Skip rest",
                                onClick = { finishRest() },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Phase.DONE -> WorkoutDone(
                    completedSteps = completedSteps,
                    totalSteps = steps.size,
                    elapsed = elapsed,
                    calories = calories.roundToInt(),
                    doneExercises = doneExercises,
                    exerciseCount = exerciseCount,
                    saved = saved,
                    onSave = { saveAndFinish() },
                    onDiscard = onExit
                )
            }
        }
    }
}
