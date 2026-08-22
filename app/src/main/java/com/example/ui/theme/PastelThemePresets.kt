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
    ),
    CYBERPUNK_NEON(
        id = "cyberpunk_neon",
        title = "Cyberpunk Neon",
        description = "Vibrant electric pink, cyan & deep dark hues",
        primaryColor = Color(0xFFFF007F),
        secondaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFB400FF),
        lightBg = Color(0xFFFDE8F3),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF0A0012),
        darkSurface = Color(0xFF140026),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFFFF007F), Color(0xFFB400FF), Color(0xFF00E5FF)))
    ),
    MIDNIGHT_OCEAN(
        id = "midnight_ocean",
        title = "Midnight Ocean",
        description = "Deep nautical blues and soft moonlit teal",
        primaryColor = Color(0xFF0EA5E9),
        secondaryColor = Color(0xFF14B8A6),
        accentColor = Color(0xFF38BDF8),
        lightBg = Color(0xFFF0F9FF),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF04101D),
        darkSurface = Color(0xFF0B1C30),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFF14B8A6)))
    ),
    MATCHA_LATTE(
        id = "matcha_latte",
        title = "Matcha Latte",
        description = "Calm organic greens and soft cream",
        primaryColor = Color(0xFF84CC16),
        secondaryColor = Color(0xFFEAB308),
        accentColor = Color(0xFFA3E635),
        lightBg = Color(0xFFF7FEE7),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF111A0C),
        darkSurface = Color(0xFF1A2614),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFF84CC16), Color(0xFFA3E635), Color(0xFFEAB308)))
    ),
    VANILLA_CREAM(
        id = "vanilla_cream",
        title = "Vanilla Cream",
        description = "Warm inviting beige, honey & soft mocha",
        primaryColor = Color(0xFFD97706),
        secondaryColor = Color(0xFFB45309),
        accentColor = Color(0xFFF59E0B),
        lightBg = Color(0xFFFFFBEB),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF1A1610),
        darkSurface = Color(0xFF262118),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFB45309)))
    ),
    AMOLED_PITCH_BLACK(
        id = "amoled_pitch_black",
        title = "AMOLED Pitch Black",
        description = "True deep black for battery saving and high contrast",
        primaryColor = Color(0xFF7C5CFC),
        secondaryColor = Color(0xFFFF7597),
        accentColor = Color(0xFF00E5FF),
        lightBg = Color(0xFFF0F0F5),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF000000),
        darkSurface = Color(0xFF0A0A0A),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFF000000), Color(0xFF111111), Color(0xFF7C5CFC)))
    ),
    KAWAII_PASTEL(
        id = "kawaii_pastel",
        title = "Kawaii Pastel",
        description = "Extremely cute and sweet candy tones",
        primaryColor = Color(0xFFFF9ECE),
        secondaryColor = Color(0xFFB5EAEA),
        accentColor = Color(0xFFF38BA0),
        lightBg = Color(0xFFFFF0F5),
        lightSurface = Color(0xFFFFFFFF),
        darkBg = Color(0xFF1F1119),
        darkSurface = Color(0xFF2B1824),
        previewGradient = Brush.horizontalGradient(listOf(Color(0xFFFF9ECE), Color(0xFFF38BA0), Color(0xFFB5EAEA)))
    );

    companion object {
        fun fromId(id: String): PastelThemePreset {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: LAVENDER_GLOW
        }
    }
}
