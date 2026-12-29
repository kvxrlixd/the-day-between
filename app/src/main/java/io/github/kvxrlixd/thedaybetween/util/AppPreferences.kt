package io.github.kvxrlixd.thedaybetween.util

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val skipIfLogged: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showDailyPrompt: Boolean = true,
    val showWeekStrip: Boolean = true,
    val use24HourTime: Boolean = false,
)

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("day_between_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    val current: AppSettings get() = _settings.value

    private fun load(): AppSettings {
        val themeName = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val theme = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
        return AppSettings(
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, true),
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 20),
            reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0),
            skipIfLogged = prefs.getBoolean(KEY_SKIP_IF_LOGGED, true),
            themeMode = theme,
            showDailyPrompt = prefs.getBoolean(KEY_SHOW_PROMPT, true),
            showWeekStrip = prefs.getBoolean(KEY_SHOW_WEEK_STRIP, true),
            use24HourTime = prefs.getBoolean(KEY_USE_24H, false),
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, next.reminderEnabled)
            .putInt(KEY_REMINDER_HOUR, next.reminderHour)
            .putInt(KEY_REMINDER_MINUTE, next.reminderMinute)
            .putBoolean(KEY_SKIP_IF_LOGGED, next.skipIfLogged)
            .putString(KEY_THEME, next.themeMode.name)
            .putBoolean(KEY_SHOW_PROMPT, next.showDailyPrompt)
            .putBoolean(KEY_SHOW_WEEK_STRIP, next.showWeekStrip)
            .putBoolean(KEY_USE_24H, next.use24HourTime)
            .apply()
    }

    companion object {
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_SKIP_IF_LOGGED = "skip_if_logged"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_SHOW_PROMPT = "show_daily_prompt"
        private const val KEY_SHOW_WEEK_STRIP = "show_week_strip"
        private const val KEY_USE_24H = "use_24h"
    }
}
