package com.ehsan.fitehsan.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FitColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = Ink300,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = Ink900,
    onSurface = White,
    surfaceVariant = Ink800,
    onSurfaceVariant = Ink300,
    outline = Ink500,
    outlineVariant = Ink700,
    error = Color(0xFFFF453A),
    onError = Black
)

private val FitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FitEhsanTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            // App is always dark, so status and navigation bar icons stay light.
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = FitColorScheme,
        typography = FitTypography,
        shapes = FitShapes
    ) {
        // Text outside a Surface would otherwise default to black.
        CompositionLocalProvider(
            LocalContentColor provides FitColorScheme.onBackground,
            content = content
        )
    }
}
