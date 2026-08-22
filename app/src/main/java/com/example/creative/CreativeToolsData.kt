package com.example.creative

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix

data class VideoTemplate(
    val id: String,
    val title: String,
    val description: String,
    val tag: String,
    val durationText: String,
    val resolution: String,
    val fps: Int,
    val filterName: String,
    val aspectRatio: String,
    val drawableResName: String
)

data class ColorFilterPreset(
    val name: String,
    val label: String,
    val description: String,
    val previewColorStart: Color,
    val previewColorEnd: Color,
    val matrix: FloatArray? = null
)

data class VideoEffect(
    val id: String,
    val title: String,
    val iconName: String,
    val description: String,
    val isEnabled: Boolean = false
)

data class FramePreset(
    val name: String,
    val label: String,
    val description: String,
    val type: FrameType
)

enum class FrameType {
    NONE, POLAROID, FILM_ROLL, CUTE_HEARTS, NEON_GLOW, CINEMATIC_BARS
}

object CreativeToolsData {
    val framePresets = listOf(
        FramePreset("None", "None", "No overlay frame", FrameType.NONE),
        FramePreset("Polaroid", "Polaroid", "Vintage instant camera frame", FrameType.POLAROID),
        FramePreset("FilmRoll", "Film Roll", "Analog 35mm film borders", FrameType.FILM_ROLL),
        FramePreset("CuteHearts", "Cute Hearts", "Kawaii pastel hearts overlay", FrameType.CUTE_HEARTS),
        FramePreset("NeonGlow", "Neon Glow", "Cyberpunk neon border glow", FrameType.NEON_GLOW),
        FramePreset("CinematicBars", "Cinematic", "Widescreen letterbox bars", FrameType.CINEMATIC_BARS)
    )

    val templates = listOf(
        VideoTemplate(
            id = "cinematic_vlog",
            title = "Cinematic Vlog",
            description = "Perfect for travel & lifestyle with soft lavender tone curve",
            tag = "Featured",
            durationText = "00:32",
            resolution = "4K",
            fps = 60,
            filterName = "Cinematic",
            aspectRatio = "16:9",
            drawableResName = "thumb_mountains"
        ),
        VideoTemplate(
            id = "urban_life",
            title = "Urban Life",
            description = "High clarity architectural lighting with golden hour glow",
            tag = "Trending",
            durationText = "00:28",
            resolution = "4K",
            fps = 60,
            filterName = "Warm",
            aspectRatio = "16:9",
            drawableResName = "thumb_city"
        ),
        VideoTemplate(
            id = "travel_coastal",
            title = "Coastal Journey",
            description = "Crisp azure waters with gentle pastel cliff highlights",
            tag = "Popular",
            durationText = "00:24",
            resolution = "1080p",
            fps = 60,
            filterName = "Cool",
            aspectRatio = "16:9",
            drawableResName = "thumb_coastal"
        ),
        VideoTemplate(
            id = "sunset_dream",
            title = "Sunset Dream",
            description = "Soft glowing pink and peach aesthetic for golden hour moments",
            tag = "Aesthetic",
            durationText = "00:45",
            resolution = "4K",
            fps = 24,
            filterName = "Dreamy",
            aspectRatio = "16:9",
            drawableResName = "thumb_mountains"
        )
    )

    val filterPresets = listOf(
        ColorFilterPreset(
            name = "None",
            label = "Original",
            description = "Pure sensor capture without color grading",
            previewColorStart = Color(0xFFD4D4D4),
            previewColorEnd = Color(0xFFA0A0A0)
        ),
        ColorFilterPreset(
            name = "Cyberpunk",
            label = "Cyber Neon",
            description = "Electric magenta highlights and high-voltage cyan glow",
            previewColorStart = Color(0xFFFF007F),
            previewColorEnd = Color(0xFF00F0FF),
            matrix = floatArrayOf(
                1.4f, 0f, 0.2f, 0f, 25f,
                0f, 0.9f, 0.3f, 0f, 5f,
                0.2f, 0.1f, 1.5f, 0f, 35f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "GoldenHour",
            label = "Golden Hour",
            description = "Rich warm sunset amber glow with soft luminous highlights",
            previewColorStart = Color(0xFFFFB300),
            previewColorEnd = Color(0xFFFF6F00),
            matrix = floatArrayOf(
                1.35f, 0.05f, 0f, 0f, 25f,
                0.05f, 1.15f, 0f, 0f, 15f,
                0f, 0f, 0.75f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Emerald",
            label = "Emerald Forest",
            description = "Lush botanical greens with deep cinematic shadows",
            previewColorStart = Color(0xFF2E7D32),
            previewColorEnd = Color(0xFF81C784),
            matrix = floatArrayOf(
                0.85f, 0f, 0f, 0f, 0f,
                0.1f, 1.35f, 0.1f, 0f, 20f,
                0f, 0.1f, 1.05f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "PastelSakura",
            label = "Pastel Sakura",
            description = "Delicate cherry blossom pinks and dreamy soft whites",
            previewColorStart = Color(0xFFFF80AB),
            previewColorEnd = Color(0xFFFFF9C4),
            matrix = floatArrayOf(
                1.25f, 0.05f, 0.1f, 0f, 20f,
                0.05f, 1.05f, 0.05f, 0f, 10f,
                0.1f, 0.05f, 1.25f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "TealOrange",
            label = "Teal & Orange",
            description = "Hollywood blockbuster cinematic grade with complementary contrast",
            previewColorStart = Color(0xFF00838F),
            previewColorEnd = Color(0xFFFF8A65),
            matrix = floatArrayOf(
                1.3f, 0f, 0f, 0f, 15f,
                0f, 1.05f, 0.1f, 0f, 5f,
                0f, 0.15f, 1.25f, 0f, 20f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "TokyoNight",
            label = "Tokyo Midnight",
            description = "Moody midnight indigo shadows with vivid neon accents",
            previewColorStart = Color(0xFF1A237E),
            previewColorEnd = Color(0xFFE040FB),
            matrix = floatArrayOf(
                1.1f, 0f, 0.3f, 0f, 10f,
                0f, 0.85f, 0.2f, 0f, -5f,
                0.2f, 0.1f, 1.45f, 0f, 30f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Warm",
            label = "Warm Peach",
            description = "Golden pastel warmth and soft skin tones",
            previewColorStart = Color(0xFFFFB088),
            previewColorEnd = Color(0xFFFF7597),
            matrix = floatArrayOf(
                1.2f, 0f, 0f, 0f, 20f,
                0f, 1.05f, 0f, 0f, 10f,
                0f, 0f, 0.9f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Cool",
            label = "Cool Breeze",
            description = "Crisp lavender-blue tones with modern clarity",
            previewColorStart = Color(0xFF8C66FF),
            previewColorEnd = Color(0xFF63B3ED),
            matrix = floatArrayOf(
                0.9f, 0f, 0f, 0f, 0f,
                0f, 1.0f, 0f, 0f, 5f,
                0f, 0f, 1.25f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Vintage",
            label = "Vintage 90s",
            description = "Mellow filmic saturation with gentle fade and analog warmth",
            previewColorStart = Color(0xFFD9B99B),
            previewColorEnd = Color(0xFF947764),
            matrix = floatArrayOf(
                1.1f, 0.1f, 0f, 0f, 15f,
                0.05f, 1.0f, 0f, 0f, 10f,
                0f, 0.1f, 0.85f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Sepia",
            label = "Sepia 1970s",
            description = "Timeless rustic monochrome sepia warmth and grain feel",
            previewColorStart = Color(0xFF6D4C41),
            previewColorEnd = Color(0xFFFFCC80),
            matrix = floatArrayOf(
                0.393f * 1.2f, 0.769f * 1.2f, 0.189f * 1.2f, 0f, 20f,
                0.349f * 1.1f, 0.686f * 1.1f, 0.168f * 1.1f, 0f, 10f,
                0.272f * 0.9f, 0.534f * 0.9f, 0.131f * 0.9f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Sunset",
            label = "Sunset Violet",
            description = "Radiant twilight purple and soft peach horizon glow",
            previewColorStart = Color(0xFF7B1FA2),
            previewColorEnd = Color(0xFFFF8A80),
            matrix = floatArrayOf(
                1.3f, 0f, 0.2f, 0f, 20f,
                0f, 0.95f, 0.1f, 0f, 5f,
                0.15f, 0.05f, 1.35f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Dreamy",
            label = "Dreamy",
            description = "Soft lavender glow and gentle highlights",
            previewColorStart = Color(0xFFE2D4F8),
            previewColorEnd = Color(0xFFFFC6E0),
            matrix = floatArrayOf(
                1.15f, 0f, 0.1f, 0f, 15f,
                0.05f, 1.05f, 0.05f, 0f, 10f,
                0.1f, 0.05f, 1.2f, 0f, 20f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Cinematic",
            label = "Cinematic Slate",
            description = "High dynamic contrast movie tone curve",
            previewColorStart = Color(0xFF38B2AC),
            previewColorEnd = Color(0xFFED8936),
            matrix = floatArrayOf(
                1.2f, 0f, 0f, 0f, 10f,
                0f, 1.0f, 0f, 0f, 0f,
                0f, 0f, 1.15f, 0f, 15f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Noir",
            label = "Noir B&W",
            description = "High dynamic contrast monochrome",
            previewColorStart = Color(0xFF4A5568),
            previewColorEnd = Color(0xFF1A202C),
            matrix = floatArrayOf(
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Matcha",
            label = "Matcha Mood",
            description = "Subtle earthy sage green and minimalist organic tones",
            previewColorStart = Color(0xFF689F38),
            previewColorEnd = Color(0xFFDCEDC8),
            matrix = floatArrayOf(
                0.95f, 0.05f, 0f, 0f, 5f,
                0.05f, 1.25f, 0.05f, 0f, 15f,
                0f, 0.05f, 0.95f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            )
        ),
        ColorFilterPreset(
            name = "Lavender",
            label = "Lavender Haze",
            description = "Lizardshot signature pastel purple mood",
            previewColorStart = Color(0xFF9F7AEA),
            previewColorEnd = Color(0xFFB794F4),
            matrix = floatArrayOf(
                1.1f, 0f, 0.15f, 0f, 20f,
                0f, 0.95f, 0.1f, 0f, 5f,
                0.15f, 0f, 1.3f, 0f, 30f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    fun getColorFilter(presetName: String): ColorFilter? {
        val preset = filterPresets.find { it.name.equals(presetName, ignoreCase = true) }
        val matrix = preset?.matrix ?: return null
        return ColorFilter.colorMatrix(ColorMatrix(matrix))
    }
}
