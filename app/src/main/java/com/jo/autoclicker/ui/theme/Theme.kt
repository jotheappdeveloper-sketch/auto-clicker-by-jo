package com.jo.autoclicker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Dark-only color scheme used throughout the app.
 *
 * The palette is intentionally dark with soft indigo accents and
 * smoked-glass surface tones so the UI feels premium and unobtrusive
 * while the user's primary app is running behind the overlay.
 */
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = OnSurfacePrimary,

    secondary = Secondary,
    onSecondary = SurfaceDark,
    secondaryContainer = Secondary.copy(alpha = 0.2f),
    onSecondaryContainer = Secondary,

    tertiary = StatusInfo,
    onTertiary = SurfaceDark,
    tertiaryContainer = StatusInfo.copy(alpha = 0.15f),
    onTertiaryContainer = StatusInfo,

    error = StatusStop,
    onError = Color.White,
    errorContainer = StatusStop.copy(alpha = 0.15f),
    onErrorContainer = StatusStop,

    background = SurfaceDark,
    onBackground = OnSurfacePrimary,

    surface = SurfaceDim,
    onSurface = OnSurfacePrimary,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceSecondary,

    surfaceContainerLowest = SurfaceDark,
    surfaceContainerLow = SurfaceDim,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,

    outline = GlassBorder,
    outlineVariant = OnSurfaceTertiary,

    inverseSurface = OnSurfacePrimary,
    inverseOnSurface = SurfaceDark,
    inversePrimary = PrimaryVariant,

    scrim = SmokedOverlay,
)

/**
 * Root theme composable for Auto Clicker By Jo.
 *
 * This is a **dark-only** theme – the [darkTheme] parameter is accepted
 * for API compatibility but always resolves to the dark scheme.
 *
 * The composable also makes the system status bar transparent so the
 * scaffold background bleeds edge-to-edge.
 *
 * Usage:
 * ```kotlin
 * AutoClickerTheme {
 *     Scaffold { /* ... */ }
 * }
 * ```
 *
 * @param darkTheme Ignored; always dark. Kept for potential future use.
 * @param content The composable tree to theme.
 */
@Composable
fun AutoClickerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = DarkColorScheme

    // Make the status / navigation bars transparent and use light icons if in an Activity context.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            if (activity != null) {
                val window = activity.window
                WindowCompat.setDecorFitsSystemWindows(window, false)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AutoClickerTypography,
        shapes = AutoClickerShapes,
        content = content,
    )
}
