package io.github.kvxrlixd.thedaybetween.util

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class RepeatMode(val label: String) {
    ONCE("Once"),
    DAILY("Daily"),
    WEEKDAYS("Weekdays"),
}

data class TaskReminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val hour: Int,
    val minute: Int,
    val repeat: RepeatMode = RepeatMode.DAILY,
    val enabled: Boolean = true,
) {
    fun formattedTime(use24Hour: Boolean): String {
        val t = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        return t.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
}

class TaskReminderStore(context: Context) {
    private val prefs = context.getSharedPreferences("day_between_tasks", Context.MODE_PRIVATE)
    private val _reminders = MutableStateFlow(load())
    val reminders: StateFlow<List<TaskReminder>> = _reminders.asStateFlow()

    val current: List<TaskReminder> get() = _reminders.value

    private fun load(): List<TaskReminder> {
        val raw = prefs.getString(KEY_LIST, null) ?: return emptyList()
        return runCatching { fromJson(raw) }.getOrDefault(emptyList())
    }

    fun upsert(reminder: TaskReminder): List<TaskReminder> {
        val updated = (_reminders.value.filterNot { it.id == reminder.id } + reminder)
            .sortedWith(compareBy({ it.hour }, { it.minute }, { it.title }))
        save(updated)
        return updated
    }

    fun delete(id: String): List<TaskReminder> {
        val updated = _reminders.value.filterNot { it.id == id }
        save(updated)
        return updated
    }

    fun setEnabled(id: String, enabled: Boolean): TaskReminder? {
        val target = _reminders.value.firstOrNull { it.id == id } ?: return null
        val updated = target.copy(enabled = enabled)
        upsert(updated)
        return updated
    }

    private fun save(list: List<TaskReminder>) {
        _reminders.value = list
        prefs.edit().putString(KEY_LIST, toJson(list)).apply()
    }

    companion object {
        private const val KEY_LIST = "task_reminders_json"

        fun nextTriggerMillis(
            reminder: TaskReminder,
            now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault()),
        ): Long {
            var candidate = now
                .withHour(reminder.hour.coerceIn(0, 23))
                .withMinute(reminder.minute.coerceIn(0, 59))
                .withSecond(0)
                .withNano(0)
            if (!candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
            if (reminder.repeat == RepeatMode.WEEKDAYS) {
                while (candidate.dayOfWeek == DayOfWeek.SATURDAY || candidate.dayOfWeek == DayOfWeek.SUNDAY) {
                    candidate = candidate.plusDays(1)
                }
            }
            return candidate.toInstant().toEpochMilli()
        }

        fun toJson(list: List<TaskReminder>): String {
            val arr = JSONArray()
            list.forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("title", r.title)
                        put("note", r.note)
                        put("hour", r.hour)
                        put("minute", r.minute)
                        put("repeat", r.repeat.name)
                        put("enabled", r.enabled)
                    },
                )
            }
            return arr.toString()
        }

        fun fromJson(raw: String): List<TaskReminder> {
            val arr = JSONArray(raw)
            return buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val title = obj.optString("title").trim()
                    if (title.isEmpty()) continue
                    val repeatName = obj.optString("repeat", RepeatMode.DAILY.name)
                    val repeat = RepeatMode.entries.firstOrNull { it.name == repeatName } ?: RepeatMode.DAILY
                    add(
                        TaskReminder(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            title = title,
                            note = obj.optString("note", ""),
                            hour = obj.optInt("hour", 9).coerceIn(0, 23),
                            minute = obj.optInt("minute", 0).coerceIn(0, 59),
                            repeat = repeat,
                            enabled = obj.optBoolean("enabled", true),
                        ),
                    )
                }
            }
        }
    }
}
