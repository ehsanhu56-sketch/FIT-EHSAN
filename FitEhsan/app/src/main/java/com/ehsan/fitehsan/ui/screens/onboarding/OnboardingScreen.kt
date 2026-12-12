package com.ehsan.fitehsan.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.R
import com.ehsan.fitehsan.domain.model.Equipment
import com.ehsan.fitehsan.domain.model.FitnessLevel
import com.ehsan.fitehsan.domain.model.Gender
import com.ehsan.fitehsan.domain.model.Goal
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.ui.components.FitLogoMark
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassChip
import com.ehsan.fitehsan.ui.components.GlassStepper
import com.ehsan.fitehsan.ui.components.GlassTextField
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.Ink500
import com.ehsan.fitehsan.ui.theme.White

private const val LAST_STEP = 4

@Composable
fun OnboardingScreen(onComplete: (UserProfile) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableIntStateOf(25) }
    var gender by rememberSaveable { mutableStateOf(Gender.MALE) }
    var height by rememberSaveable { mutableIntStateOf(175) }
    var weight by rememberSaveable { mutableIntStateOf(70) }
    var goal by rememberSaveable { mutableStateOf(Goal.STAY_FIT) }
    var level by rememberSaveable { mutableStateOf(FitnessLevel.BEGINNER) }
    var equipment by rememberSaveable { mutableStateOf(Equipment.NONE) }
    var days by rememberSaveable { mutableIntStateOf(3) }
    var submitting by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = step > 0 && !submitting) { step-- }

    val canContinue = if (step == 0) name.isNotBlank() else true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        StepIndicator(current = step, total = LAST_STEP + 1)
        Spacer(Modifier.height(24.dp))

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(350)) { it / 4 * dir } + fadeIn(tween(350))) togetherWith
                    (slideOutHorizontally(tween(350)) { -it / 4 * dir } + fadeOut(tween(200)))
            },
            label = "onboardingStep"
        ) { page ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (page) {
                    0 -> {
                        FitLogoMark(width = 84.dp, animate = false)
                        Spacer(Modifier.height(8.dp))
                        StepTitle("Welcome to FIT EHSAN", "Let's build a plan around you. What should we call you?")
                        GlassTextField(
                            value = name,
                            onValueChange = { name = it.take(24) },
                            label = "Your name"
                        )
                    }

                    1 -> {
                        StepTitle("About you", "Used to personalise calories and your BMI.")
                        SectionHeader("Gender")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Gender.entries.forEach { g ->
                                GlassChip(g.label, selected = gender == g, onClick = { gender = g })
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        GlassStepper(
                            label = "Age",
                            valueText = "$age",
                            onMinus = { age = (age - 1).coerceAtLeast(13) },
                            onPlus = { age = (age + 1).coerceAtMost(90) }
                        )
                        GlassStepper(
                            label = "Height",
                            valueText = "$height cm",
                            onMinus = { height = (height - 1).coerceAtLeast(120) },
                            onPlus = { height = (height + 1).coerceAtMost(230) }
                        )
                        GlassStepper(
                            label = "Weight",
                            valueText = "$weight kg",
                            onMinus = { weight = (weight - 1).coerceAtLeast(30) },
                            onPlus = { weight = (weight + 1).coerceAtMost(250) }
                        )
                    }

                    2 -> {
                        StepTitle("Your goal", "This shapes your sets, reps and rest times.")
                        Goal.entries.forEach { g ->
                            SelectableCard(g.label, g.blurb, goal == g) { goal = g }
                        }
                    }

                    3 -> {
                        StepTitle("Your experience", "We'll match exercise difficulty to your level.")
                        FitnessLevel.entries.forEach { l ->
                            SelectableCard(l.label, levelBlurb(l), level == l) { level = l }
                        }
                    }

                    else -> {
                        StepTitle("Your setup", "Only exercises you can actually do will be picked.")
                        Equipment.entries.forEach { e ->
                            SelectableCard(e.label, equipmentBlurb(e), equipment == e) { equipment = e }
                        }
                        Spacer(Modifier.height(4.dp))
                        SectionHeader("Training days per week")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (2..6).forEach { d ->
                                GlassChip("$d", selected = days == d, onClick = { days = d })
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (step > 0) {
                GlassButton(
                    text = "Back",
                    onClick = { step-- },
                    modifier = Modifier.weight(1f),
                    filled = false,
                    enabled = !submitting
                )
            }
            GlassButton(
                text = if (step == LAST_STEP) "Build my plan" else stringResource(R.string.action_continue),
                onClick = {
                    if (step == LAST_STEP) {
                        submitting = true
                        onComplete(
                            UserProfile(
                                name = name.trim(),
                                age = age,
                                gender = gender,
                                heightCm = height,
                                weightKg = weight.toFloat(),
                                goal = goal,
                                level = level,
                                equipment = equipment,
                                daysPerWeek = days,
                                onboardingDone = true
                            )
                        )
                    } else step++
                },
                modifier = Modifier.weight(1f),
                enabled = canContinue && !submitting
            )
        }
    }
}

@Composable
private fun StepIndicator(current: Int, total: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            val color by animateColorAsState(
                targetValue = if (index <= current) White else Color(0x33FFFFFF),
                animationSpec = tween(300),
                label = "segment"
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = White)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Ink300)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SelectableCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        strong = selected,
        highlight = selected,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Ink300)
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) White else Ink500
            )
        }
    }
}

private fun levelBlurb(level: FitnessLevel) = when (level) {
    FitnessLevel.BEGINNER -> "New to training, or coming back after a break"
    FitnessLevel.INTERMEDIATE -> "Train regularly and know the basics"
    FitnessLevel.ADVANCED -> "Years of consistent, structured training"
}

private fun equipmentBlurb(equipment: Equipment) = when (equipment) {
    Equipment.NONE -> "No equipment needed, train anywhere"
    Equipment.DUMBBELLS -> "A pair of dumbbells at home"
    Equipment.GYM -> "Barbells, cables and machines"
}
