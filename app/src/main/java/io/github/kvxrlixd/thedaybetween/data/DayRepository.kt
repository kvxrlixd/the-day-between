package io.github.kvxrlixd.thedaybetween.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class DayRepository(private val dao: DayEntryDao, scope: CoroutineScope) {
    // Saves are queued so they happen in order, even if the screen closes.
    private val writes = Channel<DayEntry>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (entry in writes) {
                runCatching {
                    if (entry.isEmpty) dao.delete(entry.date) else dao.upsert(entry)
                }.onFailure { Log.e("DayRepository", "Could not save", it) }
            }
        }
    }

    suspend fun get(date: String): DayEntry? = dao.get(date)

    fun observeAll(): Flow<List<DayEntry>> = dao.observeAll()

    fun observeStarred(): Flow<List<DayEntry>> = dao.observeStarred()

    fun save(entry: DayEntry) {
        writes.trySend(entry)
    }

    suspend fun delete(date: String) {
        dao.delete(date)
    }

    suspend fun importEntries(entries: List<DayEntry>) {
        if (entries.isNotEmpty()) {
            dao.upsertAll(entries)
        }
    }
}
