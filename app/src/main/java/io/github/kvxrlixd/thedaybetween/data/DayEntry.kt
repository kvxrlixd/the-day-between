package io.github.kvxrlixd.thedaybetween.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One day. The date is stored as ISO text, for example 2026-12-29. */
@Entity(tableName = "day_entry")
data class DayEntry(
    @PrimaryKey val date: String,
    val mood: Int? = null,
    val did: String = "",
    val toRemember: String = "",
    val happy: String = "",
    val frustration: String = "",
    val plan: String = "",
    val rememberStarred: Boolean = false,
    val happyStarred: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
) {
    val isEmpty: Boolean
        get() = mood == null &&
            listOf(did, toRemember, happy, frustration, plan).all { it.isBlank() }

    val filledPromptCount: Int
        get() = listOf(did, toRemember, happy, frustration, plan).count { it.isNotBlank() }

    val hasStarredMemory: Boolean
        get() = (rememberStarred && toRemember.isNotBlank()) ||
            (happyStarred && happy.isNotBlank())

    /** Best short summary line for history cards and previews. */
    val previewText: String
        get() = listOf(toRemember, happy, did, plan, frustration)
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?: ""
}
