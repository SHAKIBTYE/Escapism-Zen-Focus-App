package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkZenColorScheme = darkColorScheme(
    primary = DarkZenAmber,
    onPrimary = DarkZenBg,
    primaryContainer = DarkZenSurfaceHigh,
    onPrimaryContainer = DarkZenAmberLight,
    secondary = DarkZenAmberLight,
    onSecondary = DarkZenBg,
    secondaryContainer = DarkZenSurfaceHigh,
    onSecondaryContainer = DarkZenTextPrimary,
    tertiary = DarkZenGreen,
    onTertiary = DarkZenBg,
    error = DarkZenRed,
    onError = DarkZenTextPrimary,
    background = DarkZenBg,
    onBackground = DarkZenTextPrimary,
    surface = DarkZenSurface,
    onSurface = DarkZenTextPrimary,
    surfaceVariant = DarkZenSurfaceHigh,
    onSurfaceVariant = DarkZenTextSecondary,
    outline = DarkZenAmberDark
)

@Composable
fun EscapismTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = DarkZenBg.toArgb()
                window.navigationBarColor = DarkZenBg.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = DarkZenColorScheme,
        typography = Typography,
        content = content
    )
}
