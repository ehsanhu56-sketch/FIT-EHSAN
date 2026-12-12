package com.ehsan.fitehsan.ui.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.domain.model.Equipment
import com.ehsan.fitehsan.domain.model.FitnessLevel
import com.ehsan.fitehsan.domain.model.Gender
import com.ehsan.fitehsan.domain.model.Goal
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.domain.usecase.ProgressCalculator
import com.ehsan.fitehsan.ui.components.BottomBarClearance
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.GlassCard
import com.ehsan.fitehsan.ui.components.GlassChip
import com.ehsan.fitehsan.ui.components.GlassStepper
import com.ehsan.fitehsan.ui.components.GlassTextField
import com.ehsan.fitehsan.ui.components.Reveal
import com.ehsan.fitehsan.ui.components.ScreenHeader
import com.ehsan.fitehsan.ui.components.SectionHeader
import com.ehsan.fitehsan.ui.components.StatTile
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.Ink500
import com.ehsan.fitehsan.ui.theme.Ink800
import com.ehsan.fitehsan.ui.theme.White

@Composable
fun ProfileScreen(
    profile: UserProfile,
    onSave: (UserProfile) -> Unit,
    onReset: () -> Unit
) {
    var name by rememberSaveable(profile) { mutableStateOf(profile.name) }
    var age by rememberSaveable(profile) { mutableIntStateOf(profile.age) }
    var gender by rememberSaveable(profile) { mutableStateOf(profile.gender) }
    var height by rememberSaveable(profile) { mutableIntStateOf(profile.heightCm) }
    var weight by rememberSaveable(profile) { mutableFloatStateOf(profile.weightKg) }
    var goal by rememberSaveable(profile) { mutableStateOf(profile.goal) }
    var level by rememberSaveable(profile) { mutableStateOf(profile.level) }
    var equipment by rememberSaveable(profile) { mutableStateOf(profile.equipment) }
    var days by rememberSaveable(profile) { mutableIntStateOf(profile.daysPerWeek) }
    var showReset by rememberSaveable { mutableStateOf(false) }

    val changed = name.trim() != profile.name ||
        age != profile.age ||
        gender != profile.gender ||
        height != profile.heightCm ||
        weight != profile.weightKg ||
        goal != profile.goal ||
        level != profile.level ||
        equipment != profile.equipment ||
        days != profile.daysPerWeek

    val bmi = ProgressCalculator.bmi(profile.heightCm, profile.weightKg)

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            containerColor = Ink800,
            titleContentColor = White,
            textContentColor = Ink300,
            title = { Text("Reset all data?") },
            text = {
                Text(
                    "This deletes your profile, plan, workout history and weight log from this device. " +
                        "The exercise library stays. This can't be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    onReset()
                }) { Text("Reset", color = Color(0xFFFF453A)) }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text("Cancel", color = Ink300) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = BottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenHeader("Profile", "Your details shape your plan") }

        item {
            Reveal(0) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    strong = true,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                profile.name.firstOrNull()?.uppercase() ?: "F",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.Black
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                profile.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = White
                            )
                            Text(
                                "${profile.goal.label} · ${profile.level.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink300
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            "%.1f".format(bmi),
                            "BMI · ${ProgressCalculator.bmiCategory(bmi)}",
                            Modifier.weight(1f)
                        )
                        StatTile(
                            "%.1f kg".format(profile.weightKg),
                            "Weight",
                            Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item { SectionHeader("Edit profile") }

        item { GlassTextField(name, { name = it.take(24) }, "Name") }

        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Gender.entries.forEach { g ->
                    GlassChip(g.label, selected = gender == g, onClick = { gender = g })
                }
            }
        }

        item {
            GlassStepper(
                label = "Age",
                valueText = "$age",
                onMinus = { age = (age - 1).coerceAtLeast(13) },
                onPlus = { age = (age + 1).coerceAtMost(90) }
            )
        }
        item {
            GlassStepper(
                label = "Height",
                valueText = "$height cm",
                onMinus = { height = (height - 1).coerceAtLeast(120) },
                onPlus = { height = (height + 1).coerceAtMost(230) }
            )
        }
        item {
            GlassStepper(
                label = "Weight",
                valueText = "%.1f kg".format(weight),
                onMinus = { weight = (weight - 0.5f).coerceAtLeast(30f) },
                onPlus = { weight = (weight + 0.5f).coerceAtMost(250f) }
            )
        }

        item { SectionHeader("Training") }

        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Goal.entries.forEach { g ->
                    GlassChip(g.label, selected = goal == g, onClick = { goal = g })
                }
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FitnessLevel.entries.forEach { l ->
                    GlassChip(l.label, selected = level == l, onClick = { level = l })
                }
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Equipment.entries.forEach { e ->
                    GlassChip(e.label, selected = equipment == e, onClick = { equipment = e })
                }
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (2..6).forEach { d ->
                    GlassChip("$d days", selected = days == d, onClick = { days = d })
                }
            }
        }

        item {
            GlassButton(
                text = "Save changes",
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.trim(),
                            age = age,
                            gender = gender,
                            heightCm = height,
                            weightKg = weight,
                            goal = goal,
                            level = level,
                            equipment = equipment,
                            daysPerWeek = days
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = changed && name.isNotBlank()
            )
        }
        item {
            Text(
                "Changing your goal, level, equipment or training days rebuilds your plan automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = Ink500
            )
        }

        item { SectionHeader("Data") }

        item {
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                Text(
                    "Everything is stored on this device. No account and no internet connection needed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink300
                )
                Spacer(Modifier.height(16.dp))
                GlassButton(
                    text = "Reset all data",
                    onClick = { showReset = true },
                    modifier = Modifier.fillMaxWidth(),
                    filled = false
                )
            }
        }

        item {
            Text(
                "FIT EHSAN · version 1.0.0",
                style = MaterialTheme.typography.labelMedium,
                color = Ink500,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
