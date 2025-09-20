package com.task.incidentreporter.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Grey color scheme
private val DarkColorScheme = darkColorScheme(
    primary = LightGreyDark,           // Light grey for dark mode
    secondary = MediumGreyDark,        // Medium grey for dark mode
    tertiary = AccentGrey,             // Accent grey
    background = VeryDarkGrey,         // Dark background
    surface = DarkGrey,                // Dark surfaces
    onPrimary = Color.Black,           // Text on primary elements
    onSecondary = Color.Black,         // Text on secondary elements
    onBackground = Color.White,        // Text on background
    onSurface = Color.White            // Text on surfaces
)

private val LightColorScheme = lightColorScheme(
    primary = MediumGrey,              // Main buttons and selected items
    secondary = WarmGrey,              // Secondary elements
    tertiary = DarkGrey,               // Accent elements
    background = GreyBackground,        // Light grey background
    surface = GreySurface,             // White surfaces
    onPrimary = Color.White,           // White text on primary (buttons)
    onSecondary = Color.White,         // White text on secondary
    onTertiary = Color.White,          // White text on tertiary
    onBackground = VeryDarkGrey,       // Dark text on light background
    onSurface = VeryDarkGrey,          // Dark text on white surfaces

    // Additional colors for better contrast
    primaryContainer = LightGrey,       // Light containers
    onPrimaryContainer = VeryDarkGrey,  // Text on light containers
    secondaryContainer = Color(0xFFE8E8E8), // Very light grey containers
    onSecondaryContainer = DarkGrey     // Text on light containers
)

@Composable
fun TaskIncidentReporterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep this false to use your custom grey colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme  // Your beautiful grey theme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}