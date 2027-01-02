package io.github.kvxrlixd.thedaybetween.ui.entry

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.kvxrlixd.thedaybetween.DayBetweenApp
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.util.AppSettings
import io.github.kvxrlixd.thedaybetween.util.AutoBackupHelper
import io.github.kvxrlixd.thedaybetween.util.DayClock
import io.github.kvxrlixd.thedaybetween.util.JournalInsights
import io.github.kvxrlixd.thedaybetween.util.JournalStats
import io.github.kvxrlixd.thedaybetween.util.TaskReminder
import io.github.kvxrlixd.thedaybetween.util.TaskReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EntryViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DayBetweenApp
    private val repository = app.repository
    private var loadedTodayDate: String? = null
    private var autoBackupJob: Job? = null
    var lastDeletedEntry: DayEntry? = null
        private set

    var entry by mutableStateOf<DayEntry?>(null)
        private set

    var editingEntry by mutableStateOf<DayEntry?>(null)
        private set

    val settings: StateFlow<AppSettings> = app.preferences.settings
    val taskReminders: StateFlow<List<TaskReminder>> = app.taskReminderStore.reminders

    val allEntries: StateFlow<List<DayEntry>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val starredEntries: StateFlow<List<DayEntry>> = repository.observeStarred()
        .map { list -> list.filter { it.hasStarredMemory } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Precomputed off the UI thread so the Insights tab opens instantaneously.
    val insights: StateFlow<JournalInsights> = allEntries
        .map { list -> JournalStats.compute(list) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JournalStats.compute(emptyList()))

    fun refresh() {
        val today = DayClock.today().toString()
        if (today == loadedTodayDate) return
        loadedTodayDate = today
        entry = null
        viewModelScope.launch {
            val loaded = repository.get(today) ?: DayEntry(date = today)
            if (loadedTodayDate == today) entry = loaded
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        app.preferences.update(transform)
    }

    fun updateToday(change: (DayEntry) -> DayEntry) {
        val current = entry ?: return
        val next = change(current).copy(updatedAt = System.currentTimeMillis())
        entry = next
        if (editingEntry?.date == next.date) {
            editingEntry = next
        }
        repository.save(next)
        scheduleAutoBackup()
    }

    fun openEntryForEditing(dateIso: String) {
        val today = entry
        if (today != null && today.date == dateIso) {
            editingEntry = today
            return
        }
        editingEntry = null
        viewModelScope.launch {
            editingEntry = repository.get(dateIso) ?: DayEntry(date = dateIso)
        }
    }

    fun updateEditingEntry(change: (DayEntry) -> DayEntry) {
        val current = editingEntry ?: return
        val next = change(current).copy(updatedAt = System.currentTimeMillis())
        editingEntry = next
        if (entry?.date == next.date) {
            entry = next
        }
        repository.save(next)
        scheduleAutoBackup()
    }

    fun deleteEditingEntry(): DayEntry? {
        val current = editingEntry ?: return null
        if (current.isEmpty) return null
        lastDeletedEntry = current
        val date = current.date
        if (entry?.date == date) {
            entry = DayEntry(date = date)
        }
        editingEntry = DayEntry(date = date)
        viewModelScope.launch {
            repository.delete(date)
            scheduleAutoBackup()
        }
        return current
    }

    fun undoDelete() {
        val restore = lastDeletedEntry ?: return
        lastDeletedEntry = null
        if (entry?.date == restore.date) {
            entry = restore
        }
        repository.save(restore)
        scheduleAutoBackup()
    }

    private fun scheduleAutoBackup() {
        val treeUri = app.preferences.current.autoBackupTreeUri ?: return
        autoBackupJob?.cancel()
        autoBackupJob = viewModelScope.launch(Dispatchers.IO) {
            delay(1_500L)
            AutoBackupHelper.writeBackup(app, treeUri, allEntries.value)
        }
    }


    fun saveTaskReminder(reminder: TaskReminder) {
        app.taskReminderStore.upsert(reminder)
        TaskReminderScheduler.schedule(app, reminder)
    }

    fun toggleTaskReminder(id: String, enabled: Boolean) {
        val updated = app.taskReminderStore.setEnabled(id, enabled) ?: return
        TaskReminderScheduler.schedule(app, updated)
    }

    fun deleteTaskReminder(id: String) {
        app.taskReminderStore.delete(id)
        TaskReminderScheduler.cancel(app, id)
    }

    suspend fun importEntries(entries: List<DayEntry>) {
        repository.importEntries(entries)
        val today = entry?.date
        if (today != null) {
            val refreshed = repository.get(today)
            if (refreshed != null) entry = refreshed
        }
    }
}
