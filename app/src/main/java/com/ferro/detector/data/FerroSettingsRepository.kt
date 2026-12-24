package com.ferro.detector.data

import android.content.Context

data class PersistedSettings(
    val theme: AppTheme = AppTheme.ALABASTER,
    val mode: DetectionMode = DetectionMode.FERROUS,
    val audioMode: AudioMode = AudioMode.GEIGER,
    val hapticsEnabled: Boolean = true,
    val sensitivity: Float = 1.0f,
    val damping: Float = 0.24f,
    val timebaseSeconds: Int = 10,
    val preferLiveHardware: Boolean = true
)

/**
 * Persists user-selected theme, sound, haptics, detection mode, and instrument tuning
 * across app closes and reopens using SharedPreferences.
 */
class FerroSettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ferro_settings_v1", Context.MODE_PRIVATE)

    fun load(): PersistedSettings {
        val themeName = prefs.getString(KEY_THEME, AppTheme.ALABASTER.name)
        val modeName = prefs.getString(KEY_MODE, DetectionMode.FERROUS.name)
        val audioName = prefs.getString(KEY_AUDIO_MODE, AudioMode.GEIGER.name)
        val theme = AppTheme.entries.firstOrNull { it.name == themeName } ?: AppTheme.ALABASTER
        val mode = DetectionMode.entries.firstOrNull { it.name == modeName } ?: DetectionMode.FERROUS
        val audio = AudioMode.entries.firstOrNull { it.name == audioName } ?: AudioMode.GEIGER
        return PersistedSettings(
            theme = theme,
            mode = mode,
            audioMode = audio,
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            sensitivity = prefs.getFloat(KEY_SENSITIVITY, 1.0f).coerceIn(0.5f, 2.5f),
            damping = prefs.getFloat(KEY_DAMPING, 0.24f).coerceIn(0.08f, 0.70f),
            timebaseSeconds = prefs.getInt(KEY_TIMEBASE, 10),
            preferLiveHardware = prefs.getBoolean(KEY_LIVE, true)
        )
    }

    fun save(
        theme: AppTheme? = null,
        mode: DetectionMode? = null,
        audioMode: AudioMode? = null,
        hapticsEnabled: Boolean? = null,
        sensitivity: Float? = null,
        damping: Float? = null,
        timebaseSeconds: Int? = null,
        preferLiveHardware: Boolean? = null
    ) {
        prefs.edit().apply {
            theme?.let { putString(KEY_THEME, it.name) }
            mode?.let { putString(KEY_MODE, it.name) }
            audioMode?.let { putString(KEY_AUDIO_MODE, it.name) }
            hapticsEnabled?.let { putBoolean(KEY_HAPTICS, it) }
            sensitivity?.let { putFloat(KEY_SENSITIVITY, it) }
            damping?.let { putFloat(KEY_DAMPING, it) }
            timebaseSeconds?.let { putInt(KEY_TIMEBASE, it) }
            preferLiveHardware?.let { putBoolean(KEY_LIVE, it) }
            apply()
        }
    }

    private companion object {
        const val KEY_THEME = "app_theme"
        const val KEY_MODE = "detection_mode"
        const val KEY_AUDIO_MODE = "audio_mode"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_SENSITIVITY = "sensitivity"
        const val KEY_DAMPING = "damping"
        const val KEY_TIMEBASE = "timebase_seconds"
        const val KEY_LIVE = "prefer_live_hardware"
    }
}
