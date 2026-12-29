package io.github.kvxrlixd.thedaybetween.util

import io.github.kvxrlixd.thedaybetween.data.DayEntry
import org.json.JSONArray
import org.json.JSONObject

object JournalExporter {
    fun toJson(entries: List<DayEntry>): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        val arr = JSONArray()
        entries.sortedBy { it.date }.forEach { e ->
            val obj = JSONObject()
            obj.put("date", e.date)
            if (e.mood != null) obj.put("mood", e.mood) else obj.put("mood", JSONObject.NULL)
            obj.put("did", e.did)
            obj.put("toRemember", e.toRemember)
            obj.put("happy", e.happy)
            obj.put("frustration", e.frustration)
            obj.put("plan", e.plan)
            obj.put("rememberStarred", e.rememberStarred)
            obj.put("happyStarred", e.happyStarred)
            obj.put("createdAt", e.createdAt)
            obj.put("updatedAt", e.updatedAt)
            arr.put(obj)
        }
        root.put("entries", arr)
        return root.toString(2)
    }

    fun fromJson(raw: String): List<DayEntry> {
        val trimmed = raw.trim()
        val arr = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONObject(trimmed).getJSONArray("entries")
        }
        val result = mutableListOf<DayEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val date = obj.optString("date").trim()
            if (date.isBlank()) continue
            val mood = if (obj.isNull("mood")) null else obj.optInt("mood").takeIf { it in 1..5 }
            val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            val entry = DayEntry(
                date = date,
                mood = mood,
                did = obj.optString("did", ""),
                toRemember = obj.optString("toRemember", ""),
                happy = obj.optString("happy", ""),
                frustration = obj.optString("frustration", ""),
                plan = obj.optString("plan", ""),
                rememberStarred = obj.optBoolean("rememberStarred", false),
                happyStarred = obj.optBoolean("happyStarred", false),
                createdAt = createdAt,
                updatedAt = obj.optLong("updatedAt", createdAt),
            )
            if (!entry.isEmpty) result.add(entry)
        }
        return result
    }

    fun toPlainText(entries: List<DayEntry>): String = buildString {
        appendLine("The Day Between")
        appendLine("===============")
        appendLine()
        entries.sortedByDescending { it.date }.forEach { e ->
            appendLine(formatEntryText(e))
            appendLine()
            appendLine("---")
            appendLine()
        }
    }

    fun formatEntryText(e: DayEntry): String = buildString {
        val moodLabel = when (e.mood) {
            1 -> "Rough (1/5)"
            2 -> "Low (2/5)"
            3 -> "Okay (3/5)"
            4 -> "Good (4/5)"
            5 -> "Great (5/5)"
            else -> null
        }
        appendLine(DayClock.formatFullDate(e.date))
        if (moodLabel != null) appendLine("Mood: $moodLabel")
        if (e.did.isNotBlank()) appendLine("What I did: ${e.did.trim()}")
        if (e.toRemember.isNotBlank()) {
            val star = if (e.rememberStarred) " *" else ""
            appendLine("To remember$star: ${e.toRemember.trim()}")
        }
        if (e.happy.isNotBlank()) {
            val star = if (e.happyStarred) " *" else ""
            appendLine("Happy moment$star: ${e.happy.trim()}")
        }
        if (e.frustration.isNotBlank()) appendLine("Frustration: ${e.frustration.trim()}")
        if (e.plan.isNotBlank()) appendLine("Future plan: ${e.plan.trim()}")
    }.trimEnd()
}
