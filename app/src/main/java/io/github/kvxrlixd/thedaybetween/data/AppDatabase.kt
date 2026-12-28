package io.github.kvxrlixd.thedaybetween.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [DayEntry::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayEntryDao(): DayEntryDao
}
