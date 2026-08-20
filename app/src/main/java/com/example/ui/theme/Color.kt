package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Lizardshot Pastel Signature Palette (Lavender, Soft Purple, Pink, Peach, Cream)
val PastelLavender = Color(0xFF8C66FF)
val PastelLavenderLight = Color(0xFFB39DDB)
val PastelPurple = Color(0xFF6C5CE7)
val PastelPurpleDark = Color(0xFF5141C4)
val PastelPink = Color(0xFFFF7597)
val PastelPinkLight = Color(0xFFFFB2C9)
val PastelPeach = Color(0xFFFF9E7D)
val PastelPeachLight = Color(0xFFFFD1C1)
val PastelCream = Color(0xFFFAF7FF)
val PastelSurface = Color(0xFFFFFFFF)
val PastelSurfaceSubtle = Color(0xFFF4F0FC)
val PastelCardBorder = Color(0xFFECE4FA)
val PastelTextPrimary = Color(0xFF1E1638)
val PastelTextSecondary = Color(0xFF6E6589)
val PastelTextTertiary = Color(0xFFA098BD)

// Dark Theme Variants
val DarkBackground = Color(0xFF0F0D17)
val DarkSurface = Color(0xFF191626)
val DarkSurfaceSubtle = Color(0xFF231F34)
val DarkCardBorder = Color(0xFF2E2945)
val DarkTextPrimary = Color(0xFFF7F5FC)
val DarkTextSecondary = Color(0xFFAAA3C7)

// Status & Accents
val AccentGold = Color(0xFFFFB800)
val AccentRed = Color(0xFFFF3B30)
val AccentGreen = Color(0xFF34C759)
val AccentCyan = Color(0xFF00C7BE)

// Gradient Brushes
val LizardshotPrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF8C66FF), Color(0xFF6C5CE7), Color(0xFF9D65FE))
)

val LizardshotPinkGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFF7597), Color(0xFFFF9E7D))
)

val LizardshotCardGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFAF6FF), Color(0xFFFFF0F5))
)

val LizardshotHeroGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFEADBFF), Color(0xFFFFDDE6), Color(0xFFFFE8DD))
)

