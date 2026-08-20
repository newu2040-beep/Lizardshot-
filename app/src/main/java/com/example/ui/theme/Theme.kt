package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

fun getPastelColorScheme(preset: PastelThemePreset, darkTheme: Boolean) = if (darkTheme) {
    darkColorScheme(
        primary = preset.primaryColor,
        onPrimary = Color.White,
        primaryContainer = preset.primaryColor.copy(alpha = 0.3f),
        onPrimaryContainer = Color.White,
        secondary = preset.secondaryColor,
        onSecondary = Color.White,
        secondaryContainer = preset.secondaryColor.copy(alpha = 0.25f),
        onSecondaryContainer = Color.White,
        tertiary = preset.accentColor,
        background = preset.darkBg,
        onBackground = Color(0xFFF7F5FC),
        surface = preset.darkSurface,
        onSurface = Color(0xFFF7F5FC),
        surfaceVariant = preset.darkSurface.copy(alpha = 0.8f),
        onSurfaceVariant = Color(0xFFAAA3C7),
        outline = Color(0xFF2E2945),
        outlineVariant = Color(0xFF383253)
    )
} else {
    lightColorScheme(
        primary = preset.primaryColor,
        onPrimary = Color.White,
        primaryContainer = preset.primaryColor.copy(alpha = 0.12f),
        onPrimaryContainer = preset.primaryColor,
        secondary = preset.secondaryColor,
        onSecondary = Color.White,
        secondaryContainer = preset.secondaryColor.copy(alpha = 0.15f),
        onSecondaryContainer = preset.secondaryColor,
        tertiary = preset.accentColor,
        background = preset.lightBg,
        onBackground = Color(0xFF1E1638),
        surface = preset.lightSurface,
        onSurface = Color(0xFF1E1638),
        surfaceVariant = preset.lightBg,
        onSurfaceVariant = Color(0xFF6E6589),
        outline = Color(0xFFECE4FA),
        outlineVariant = Color(0xFFDDD4EF)
    )
}

@Composable
fun LizardshotTheme(
    pastelThemePreset: PastelThemePreset = PastelThemePreset.LAVENDER_GLOW,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> getPastelColorScheme(pastelThemePreset, darkTheme)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    LizardshotTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

