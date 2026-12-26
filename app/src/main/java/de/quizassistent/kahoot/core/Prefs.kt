package de.quizassistent.kahoot.core

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("quiz_assistant_settings", Context.MODE_PRIVATE)

    var autoTap: Boolean
        get() = sp.getBoolean(KEY_AUTO_TAP, true)
        set(value) = sp.edit().putBoolean(KEY_AUTO_TAP, value).apply()

    var autoStart: Boolean
        get() = sp.getBoolean(KEY_AUTO_START, true)
        set(value) = sp.edit().putBoolean(KEY_AUTO_START, value).apply()

    var scanIntervalMs: Int
        get() = sp.getInt(KEY_SCAN_INTERVAL, 400)
        set(value) = sp.edit().putInt(KEY_SCAN_INTERVAL, value).apply()

    var captureMode: Int
        get() = sp.getInt(KEY_CAPTURE_MODE, 0)
        set(value) = sp.edit().putInt(KEY_CAPTURE_MODE, value).apply()

    var minConfidence: Float
        get() = sp.getFloat(KEY_MIN_CONFIDENCE, 0.55f)
        set(value) = sp.edit().putFloat(KEY_MIN_CONFIDENCE, value).apply()

    var themeMode: Int
        get() = sp.getInt(KEY_THEME, 0)
        set(value) = sp.edit().putInt(KEY_THEME, value).apply()

    companion object {
        private const val KEY_AUTO_TAP = "auto_tap"
        private const val KEY_AUTO_START = "auto_start"
        private const val KEY_SCAN_INTERVAL = "scan_interval"
        private const val KEY_CAPTURE_MODE = "capture_mode"
        private const val KEY_MIN_CONFIDENCE = "min_confidence"
        private const val KEY_THEME = "theme_mode"
    }
}
