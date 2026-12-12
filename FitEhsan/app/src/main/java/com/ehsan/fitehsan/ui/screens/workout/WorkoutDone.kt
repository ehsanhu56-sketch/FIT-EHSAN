package com.ehsan.fitehsan.ui.screens.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ehsan.fitehsan.ui.components.GlassButton
import com.ehsan.fitehsan.ui.components.StatTile
import com.ehsan.fitehsan.ui.components.formatClock
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.White

@Composable
fun WorkoutDone(
    completedSteps: Int,
    totalSteps: Int,
    elapsed: Int,
    calories: Int,
    doneExercises: Int,
    exerciseCount: Int,
    saved: Boolean,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = White,
            modifier = Modifier.size(84.dp)
        )
        Text(
            if (completedSteps >= totalSteps) "Workout complete" else "Good effort",
            style = MaterialTheme.typography.displaySmall,
            color = White,
            textAlign = TextAlign.Center
        )
        Text(
            "$completedSteps of $totalSteps sets done",
            style = MaterialTheme.typography.bodyLarge,
            color = Ink300
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(formatClock(elapsed), "Time", Modifier.weight(1f))
            StatTile("$calories", "kcal", Modifier.weight(1f))
            StatTile("$doneExercises/$exerciseCount", "Exercises", Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        GlassButton(
            text = "Save workout",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !saved
        )
        GlassButton(
            text = "Discard",
            onClick = onDiscard,
            modifier = Modifier.fillMaxWidth(),
            filled = false
        )
    }
}
