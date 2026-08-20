package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class PastelThemePreset(
    val id: String,
    val title: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val lightBg: Color,
    val lightSurface: Color,
    val darkBg: Color,
    val darkSurface: Color,
    val previewGradient: Brush
) {
    LAVENDER_GLOW(
        id = "lavender_glow",
        title = "Lavender Glow",
        description = "Signature ethereal lilac & soft violet tones",
        primaryColor = Color(0xFF7C5CFC),
        secondaryColor = Color(0xFFFF7597),
        accentColor = Color(0xFFFF9E7D),
        lightBg = Color(0xFFFAF7FF),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF0F0D17),
        darkSurface = Color(0xFF191626),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFF8C66FF), Color(0xFF6C5CE7), Color(0xFFFF7597)))
    ),
    PEACH_BLOSSOM(
        id = "peach_blossom",
        title = "Peach Blossom",
        description = "Warm pastel coral, apricot & sunshine gold",
        primaryColor = Color(0xFFFF7058),
        secondaryColor = Color(0xFFFFB300),
        accentColor = Color(0xFFFF9E7D),
        lightBg = Color(0xFFFFF9F5),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF170F0D),
        darkSurface = Color(0xFF261916),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFFFF7058), Color(0xFFFF9E7D), Color(0xFFFFCA28)))
    ),
    MINT_SAGE(
        id = "mint_sage",
        title = "Mint Sage",
        description = "Refreshing pastel eucalyptus & soft seafoam",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF06B6D4),
        accentColor = Color(0xFF34D399),
        lightBg = Color(0xFFF0FDF4),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF061510),
        darkSurface = Color(0xFF0E241D),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF34D399), Color(0xFF06B6D4)))
    ),
    ROSE_QUARTZ(
        id = "rose_quartz",
        title = "Rose Quartz",
        description = "Dreamy blush pink, cherry blossom & velvet rose",
        primaryColor = Color(0xFFEC4899),
        secondaryColor = Color(0xFF8B5CF6),
        accentColor = Color(0xFFF472B6),
        lightBg = Color(0xFFFDF2F8),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF180A13),
        darkSurface = Color(0xFF271320),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFF8B5CF6)))
    ),
    SKY_BLUE(
        id = "sky_blue",
        title = "Sky Blue",
        description = "Crisp pastel azure, cloud indigo & powder cyan",
        primaryColor = Color(0xFF3B82F6),
        secondaryColor = Color(0xFF06B6D4),
        accentColor = Color(0xFF60A5FA),
        lightBg = Color(0xFFF0F7FF),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF091220),
        darkSurface = Color(0xFF131D31),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF60A5FA), Color(0xFF06B6D4)))
    ),
    SUNSET_CORAL(
        id = "sunset_coral",
        title = "Sunset Coral",
        description = "Radiant dusk orange, twilight violet & magenta",
        primaryColor = Color(0xFFF97316),
        secondaryColor = Color(0xFFA855F7),
        accentColor = Color(0xFFFB923C),
        lightBg = Color(0xFFFFF7ED),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF1A0E08),
        darkSurface = Color(0xFF2C1910),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFA855F7)))
    );

    companion object {
        fun fromId(id: String): PastelThemePreset {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: LAVENDER_GLOW
        }
    }
}
