package io.github.kvxrlixd.thedaybetween.util

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class FontScale(val label: String, val multiplier: Float) {
    SMALL("Small", 0.9f),
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.12f),
    XL("XL", 1.24f),
}

data class AppSettings(
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val skipIfLogged: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScale: FontScale = FontScale.NORMAL,
    val dayCutoffHour: Int = 4,
    val showDailyPrompt: Boolean = true,
    val showWeekStrip: Boolean = true,
    val use24HourTime: Boolean = false,
    val autoLockTimeoutSec: Int = 0,
    val blockScreenshots: Boolean = false,
    val skyMode: String = "AUTO",
    val autoBackupTreeUri: String? = null,
)

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("day_between_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    val current: AppSettings get() = _settings.value

    private fun load(): AppSettings {
        val themeName = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val theme = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
        val fontName = prefs.getString(KEY_FONT_SCALE, FontScale.NORMAL.name)
        val font = FontScale.entries.firstOrNull { it.name == fontName } ?: FontScale.NORMAL
        return AppSettings(
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, true),
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 20),
            reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0),
            skipIfLogged = prefs.getBoolean(KEY_SKIP_IF_LOGGED, true),
            themeMode = theme,
            fontScale = font,
            dayCutoffHour = prefs.getInt(KEY_DAY_CUTOFF, 4),
            showDailyPrompt = prefs.getBoolean(KEY_SHOW_PROMPT, true),
            showWeekStrip = prefs.getBoolean(KEY_SHOW_WEEK_STRIP, true),
            use24HourTime = prefs.getBoolean(KEY_USE_24H, false),
            autoLockTimeoutSec = prefs.getInt(KEY_AUTO_LOCK_TIMEOUT, 0),
            blockScreenshots = prefs.getBoolean(KEY_BLOCK_SCREENSHOTS, false),
            skyMode = prefs.getString(KEY_SKY_MODE, "AUTO") ?: "AUTO",
            autoBackupTreeUri = prefs.getString(KEY_BACKUP_TREE_URI, null),
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        DayClock.dayStartsAtHour = next.dayCutoffHour.toLong()
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, next.reminderEnabled)
            .putInt(KEY_REMINDER_HOUR, next.reminderHour)
            .putInt(KEY_REMINDER_MINUTE, next.reminderMinute)
            .putBoolean(KEY_SKIP_IF_LOGGED, next.skipIfLogged)
            .putString(KEY_THEME, next.themeMode.name)
            .putString(KEY_FONT_SCALE, next.fontScale.name)
            .putInt(KEY_DAY_CUTOFF, next.dayCutoffHour)
            .putBoolean(KEY_SHOW_PROMPT, next.showDailyPrompt)
            .putBoolean(KEY_SHOW_WEEK_STRIP, next.showWeekStrip)
            .putBoolean(KEY_USE_24H, next.use24HourTime)
            .putInt(KEY_AUTO_LOCK_TIMEOUT, next.autoLockTimeoutSec)
            .putBoolean(KEY_BLOCK_SCREENSHOTS, next.blockScreenshots)
            .putString(KEY_SKY_MODE, next.skyMode)
            .putString(KEY_BACKUP_TREE_URI, next.autoBackupTreeUri)
            .apply()
    }

    companion object {
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_SKIP_IF_LOGGED = "skip_if_logged"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_DAY_CUTOFF = "day_cutoff_hour"
        private const val KEY_SHOW_PROMPT = "show_daily_prompt"
        private const val KEY_SHOW_WEEK_STRIP = "show_week_strip"
        private const val KEY_USE_24H = "use_24h"
        private const val KEY_AUTO_LOCK_TIMEOUT = "auto_lock_timeout_sec"
        private const val KEY_BLOCK_SCREENSHOTS = "block_screenshots"
        private const val KEY_BACKUP_TREE_URI = "auto_backup_tree_uri"
        private const val KEY_SKY_MODE = "sky_mode"
    }
}
