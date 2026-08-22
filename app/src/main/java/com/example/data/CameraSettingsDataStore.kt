package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lizardshot_settings")

data class CameraSettings(
    val resolution: String = "4K", // 4K, 1080p, 720p, 480p
    val frameRate: Int = 60, // 24, 30, 60
    val videoBitrate: String = "High (35 Mbps)", // Ultra (50 Mbps), High (35 Mbps), Balanced (20 Mbps), Standard (10 Mbps), Compact (5 Mbps)
    val stabilizationEnabled: Boolean = true,
    val gridEnabled: Boolean = true,
    val levelEnabled: Boolean = true,
    val audioQuality: String = "High Fidelity (256 kbps)", // Studio Lossless (320 kbps), High Fidelity (256 kbps), Standard (128 kbps), Voice (64 kbps)
    val audioChannels: String = "Stereo (2 Ch)",
    val audioSampleRate: String = "48 kHz (Broadcast)",
    val windNoiseReduction: Boolean = true,
    val timerDurationSeconds: Int = 0, // 0 (off), 3, 5, 10
    val saveToGallery: Boolean = true,
    val shutterSound: Boolean = true,
    val shutterSoundType: String = "dslr_pro", // dslr_pro, electronic, subtle_snap, vintage_click, mute
    val hdrVideoEnabled: Boolean = false,
    val darkTheme: Boolean = false,
    val pastelTheme: String = "lavender_glow",
    val hasCompletedOnboarding: Boolean = false,
    val selectedFilter: String = "None",
    val selectedFrame: String = "None",
    val activeAspectRatio: String = "16:9"
)

class CameraSettingsDataStore(private val context: Context) {
    private object PreferencesKeys {
        val RESOLUTION = stringPreferencesKey("camera_resolution")
        val FRAME_RATE = intPreferencesKey("camera_frame_rate")
        val VIDEO_BITRATE = stringPreferencesKey("video_bitrate")
        val STABILIZATION = booleanPreferencesKey("camera_stabilization")
        val GRID = booleanPreferencesKey("camera_grid")
        val LEVEL = booleanPreferencesKey("camera_level")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val AUDIO_CHANNELS = stringPreferencesKey("audio_channels")
        val AUDIO_SAMPLE_RATE = stringPreferencesKey("audio_sample_rate")
        val WIND_NOISE_REDUCTION = booleanPreferencesKey("wind_noise_reduction")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val SAVE_TO_GALLERY = booleanPreferencesKey("save_to_gallery")
        val SHUTTER_SOUND = booleanPreferencesKey("shutter_sound")
        val SHUTTER_SOUND_TYPE = stringPreferencesKey("shutter_sound_type")
        val HDR_VIDEO = booleanPreferencesKey("hdr_video")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PASTEL_THEME = stringPreferencesKey("pastel_theme")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_FILTER = stringPreferencesKey("selected_filter")
        val SELECTED_FRAME = stringPreferencesKey("selected_frame")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
    }

    val settingsFlow: Flow<CameraSettings> = context.dataStore.data.map { preferences ->
        CameraSettings(
            resolution = preferences[PreferencesKeys.RESOLUTION] ?: "4K",
            frameRate = preferences[PreferencesKeys.FRAME_RATE] ?: 60,
            videoBitrate = preferences[PreferencesKeys.VIDEO_BITRATE] ?: "High (35 Mbps)",
            stabilizationEnabled = preferences[PreferencesKeys.STABILIZATION] ?: true,
            gridEnabled = preferences[PreferencesKeys.GRID] ?: true,
            levelEnabled = preferences[PreferencesKeys.LEVEL] ?: true,
            audioQuality = preferences[PreferencesKeys.AUDIO_QUALITY] ?: "High Fidelity (256 kbps)",
            audioChannels = preferences[PreferencesKeys.AUDIO_CHANNELS] ?: "Stereo (2 Ch)",
            audioSampleRate = preferences[PreferencesKeys.AUDIO_SAMPLE_RATE] ?: "48 kHz (Broadcast)",
            windNoiseReduction = preferences[PreferencesKeys.WIND_NOISE_REDUCTION] ?: true,
            timerDurationSeconds = preferences[PreferencesKeys.TIMER_SECONDS] ?: 0,
            saveToGallery = preferences[PreferencesKeys.SAVE_TO_GALLERY] ?: true,
            shutterSound = preferences[PreferencesKeys.SHUTTER_SOUND] ?: true,
            shutterSoundType = preferences[PreferencesKeys.SHUTTER_SOUND_TYPE] ?: "dslr_pro",
            hdrVideoEnabled = preferences[PreferencesKeys.HDR_VIDEO] ?: false,
            darkTheme = preferences[PreferencesKeys.DARK_THEME] ?: false,
            pastelTheme = preferences[PreferencesKeys.PASTEL_THEME] ?: "lavender_glow",
            hasCompletedOnboarding = preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
            selectedFilter = preferences[PreferencesKeys.SELECTED_FILTER] ?: "None",
            selectedFrame = preferences[PreferencesKeys.SELECTED_FRAME] ?: "None",
            activeAspectRatio = preferences[PreferencesKeys.ASPECT_RATIO] ?: "16:9"
        )
    }

    suspend fun updateResolution(resolution: String) {
        context.dataStore.edit { it[PreferencesKeys.RESOLUTION] = resolution }
    }

    suspend fun updateFrameRate(frameRate: Int) {
        context.dataStore.edit { it[PreferencesKeys.FRAME_RATE] = frameRate }
    }

    suspend fun updateVideoBitrate(bitrate: String) {
        context.dataStore.edit { it[PreferencesKeys.VIDEO_BITRATE] = bitrate }
    }

    suspend fun toggleStabilization(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.STABILIZATION] = enabled }
    }

    suspend fun toggleGrid(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.GRID] = enabled }
    }

    suspend fun toggleLevel(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.LEVEL] = enabled }
    }

    suspend fun updateAudioQuality(quality: String) {
        context.dataStore.edit { it[PreferencesKeys.AUDIO_QUALITY] = quality }
    }

    suspend fun updateAudioChannels(channels: String) {
        context.dataStore.edit { it[PreferencesKeys.AUDIO_CHANNELS] = channels }
    }

    suspend fun updateAudioSampleRate(sampleRate: String) {
        context.dataStore.edit { it[PreferencesKeys.AUDIO_SAMPLE_RATE] = sampleRate }
    }

    suspend fun toggleWindNoiseReduction(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.WIND_NOISE_REDUCTION] = enabled }
    }

    suspend fun updateTimer(seconds: Int) {
        context.dataStore.edit { it[PreferencesKeys.TIMER_SECONDS] = seconds }
    }

    suspend fun toggleSaveToGallery(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SAVE_TO_GALLERY] = enabled }
    }

    suspend fun toggleShutterSound(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SHUTTER_SOUND] = enabled }
    }

    suspend fun updateShutterSoundType(typeId: String) {
        context.dataStore.edit { it[PreferencesKeys.SHUTTER_SOUND_TYPE] = typeId }
    }

    suspend fun toggleHdrVideo(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.HDR_VIDEO] = enabled }
    }

    suspend fun toggleDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.DARK_THEME] = enabled }
    }

    suspend fun updatePastelTheme(themeId: String) {
        context.dataStore.edit { it[PreferencesKeys.PASTEL_THEME] = themeId }
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        context.dataStore.edit { it[PreferencesKeys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateFilter(filter: String) {
        context.dataStore.edit { it[PreferencesKeys.SELECTED_FILTER] = filter }
    }
    
    suspend fun updateFrame(frame: String) {
        context.dataStore.edit { it[PreferencesKeys.SELECTED_FRAME] = frame }
    }

    suspend fun updateAspectRatio(ratio: String) {
        context.dataStore.edit { it[PreferencesKeys.ASPECT_RATIO] = ratio }
    }
}
