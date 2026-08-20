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
    val resolution: String = "4K", // 4K, 1080p, 720p
    val frameRate: Int = 60, // 24, 30, 60, 120
    val stabilizationEnabled: Boolean = true,
    val gridEnabled: Boolean = true,
    val levelEnabled: Boolean = true,
    val audioQuality: String = "High", // High (256kbps), Standard (128kbps)
    val timerDurationSeconds: Int = 0, // 0 (off), 3, 5, 10
    val saveToGallery: Boolean = true,
    val shutterSound: Boolean = true,
    val darkTheme: Boolean = false,
    val pastelTheme: String = "lavender_glow",
    val hasCompletedOnboarding: Boolean = false,
    val selectedFilter: String = "None",
    val activeAspectRatio: String = "16:9"
)

class CameraSettingsDataStore(private val context: Context) {

    private object PreferencesKeys {
        val RESOLUTION = stringPreferencesKey("camera_resolution")
        val FRAME_RATE = intPreferencesKey("camera_frame_rate")
        val STABILIZATION = booleanPreferencesKey("camera_stabilization")
        val GRID = booleanPreferencesKey("camera_grid")
        val LEVEL = booleanPreferencesKey("camera_level")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val SAVE_TO_GALLERY = booleanPreferencesKey("save_to_gallery")
        val SHUTTER_SOUND = booleanPreferencesKey("shutter_sound")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PASTEL_THEME = stringPreferencesKey("pastel_theme")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_FILTER = stringPreferencesKey("selected_filter")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
    }

    val settingsFlow: Flow<CameraSettings> = context.dataStore.data.map { preferences ->
        CameraSettings(
            resolution = preferences[PreferencesKeys.RESOLUTION] ?: "4K",
            frameRate = preferences[PreferencesKeys.FRAME_RATE] ?: 60,
            stabilizationEnabled = preferences[PreferencesKeys.STABILIZATION] ?: true,
            gridEnabled = preferences[PreferencesKeys.GRID] ?: true,
            levelEnabled = preferences[PreferencesKeys.LEVEL] ?: true,
            audioQuality = preferences[PreferencesKeys.AUDIO_QUALITY] ?: "High",
            timerDurationSeconds = preferences[PreferencesKeys.TIMER_SECONDS] ?: 0,
            saveToGallery = preferences[PreferencesKeys.SAVE_TO_GALLERY] ?: true,
            shutterSound = preferences[PreferencesKeys.SHUTTER_SOUND] ?: true,
            darkTheme = preferences[PreferencesKeys.DARK_THEME] ?: false,
            pastelTheme = preferences[PreferencesKeys.PASTEL_THEME] ?: "lavender_glow",
            hasCompletedOnboarding = preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
            selectedFilter = preferences[PreferencesKeys.SELECTED_FILTER] ?: "None",
            activeAspectRatio = preferences[PreferencesKeys.ASPECT_RATIO] ?: "16:9"
        )
    }

    suspend fun updateResolution(resolution: String) {
        context.dataStore.edit { it[PreferencesKeys.RESOLUTION] = resolution }
    }

    suspend fun updateFrameRate(frameRate: Int) {
        context.dataStore.edit { it[PreferencesKeys.FRAME_RATE] = frameRate }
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

    suspend fun updateTimer(seconds: Int) {
        context.dataStore.edit { it[PreferencesKeys.TIMER_SECONDS] = seconds }
    }

    suspend fun toggleSaveToGallery(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SAVE_TO_GALLERY] = enabled }
    }

    suspend fun toggleShutterSound(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SHUTTER_SOUND] = enabled }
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

    suspend fun updateAspectRatio(ratio: String) {
        context.dataStore.edit { it[PreferencesKeys.ASPECT_RATIO] = ratio }
    }
}
