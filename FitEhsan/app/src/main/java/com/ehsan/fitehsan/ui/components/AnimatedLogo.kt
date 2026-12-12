package com.ehsan.fitehsan.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ehsan.fitehsan.R
import com.ehsan.fitehsan.ui.theme.Ink300
import com.ehsan.fitehsan.ui.theme.White
import kotlinx.coroutines.delay

/** The dumbbell mark, drawn on a 62 x 28 grid (same shape as the launcher icon). */
@Composable
fun FitLogoMark(
    modifier: Modifier = Modifier,
    width: Dp = 140.dp,
    animate: Boolean = true,
    color: Color = White
) {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) progress.animateTo(1f, tween(1200, easing = LinearEasing))
        else progress.snapTo(1f)
    }

    Canvas(modifier.size(width = width, height = width * (28f / 62f))) {
        val p = progress.value
        val s = size.width / 62f
        val corner = CornerRadius(1.6f * s, 1.6f * s)

        fun stage(start: Float, end: Float): Float =
            FastOutSlowInEasing.transform(((p - start) / (end - start)).coerceIn(0f, 1f))

        // direction: -1 slides in from the left, +1 from the right
        fun plate(x: Float, y: Float, w: Float, h: Float, t: Float, direction: Float) {
            val dx = direction * (1f - t) * 14f
            drawRoundRect(
                color = color.copy(alpha = t),
                topLeft = Offset((x + dx) * s, y * s),
                size = Size(w * s, h * s),
                cornerRadius = corner
            )
        }

        // Bar grows outward from the center
        val bar = stage(0f, 0.4f)
        val barWidth = 36f * bar
        drawRoundRect(
            color = color.copy(alpha = bar),
            topLeft = Offset((13f + (36f - barWidth) / 2f) * s, 11f * s),
            size = Size(barWidth * s, 6f * s),
            cornerRadius = corner
        )

        val inner = stage(0.25f, 0.7f)
        plate(6f, 0f, 7f, 28f, inner, -1f)
        plate(49f, 0f, 7f, 28f, inner, 1f)

        val outer = stage(0.5f, 1f)
        plate(0f, 6f, 6f, 16f, outer, -1f)
        plate(56f, 6f, 6f, 16f, outer, 1f)
    }
}

@Composable
fun FitWordmark(modifier: Modifier = Modifier, animate: Boolean = true) {
    val fade = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) {
            delay(700)
            fade.animateTo(1f, tween(700))
        }
    }
    Text(
        text = "FIT EHSAN",
        modifier = modifier.graphicsLayer { alpha = fade.value },
        style = MaterialTheme.typography.displaySmall.copy(
            letterSpacing = 8.sp,
            fontWeight = FontWeight.Black
        ),
        color = White
    )
}

@Composable
private fun TaglineFade(animate: Boolean) {
    val fade = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) {
            delay(1100)
            fade.animateTo(1f, tween(700))
        }
    }
    Text(
        text = stringResource(R.string.tagline),
        modifier = Modifier.graphicsLayer { alpha = fade.value },
        style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 2.sp),
        color = Ink300
    )
}

/** Logo mark + wordmark + tagline, animated in sequence. */
@Composable
fun AnimatedLogo(
    modifier: Modifier = Modifier,
    markWidth: Dp = 150.dp,
    showTagline: Boolean = true,
    animate: Boolean = true
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        FitLogoMark(width = markWidth, animate = animate)
        Spacer(Modifier.height(28.dp))
        FitWordmark(animate = animate)
        if (showTagline) {
            Spacer(Modifier.height(8.dp))
            TaglineFade(animate)
        }
    }
}
