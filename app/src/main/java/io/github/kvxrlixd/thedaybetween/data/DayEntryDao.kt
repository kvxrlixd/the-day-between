package io.github.kvxrlixd.thedaybetween.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DayEntryDao {
    @Query("SELECT * FROM day_entry WHERE date = :date")
    suspend fun get(date: String): DayEntry?

    @Query("SELECT * FROM day_entry ORDER BY date DESC")
    fun observeAll(): Flow<List<DayEntry>>

    @Query("SELECT * FROM day_entry WHERE rememberStarred = 1 OR happyStarred = 1 ORDER BY date DESC")
    fun observeStarred(): Flow<List<DayEntry>>

    @Upsert
    suspend fun upsert(entry: DayEntry)

    @Upsert
    suspend fun upsertAll(entries: List<DayEntry>)

    @Query("DELETE FROM day_entry WHERE date = :date")
    suspend fun delete(date: String)
}
