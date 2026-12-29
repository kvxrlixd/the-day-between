package io.github.kvxrlixd.thedaybetween

import android.app.Application
import androidx.room.Room
import io.github.kvxrlixd.thedaybetween.data.AppDatabase
import io.github.kvxrlixd.thedaybetween.data.DayRepository
import io.github.kvxrlixd.thedaybetween.security.AppLockManager
import io.github.kvxrlixd.thedaybetween.util.AppPreferences
import io.github.kvxrlixd.thedaybetween.util.DayClock
import io.github.kvxrlixd.thedaybetween.util.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class DayBetweenApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val preferences by lazy { AppPreferences(this) }
    val lockManager by lazy { AppLockManager(this) }

    val repository by lazy {
        val database = Room.databaseBuilder(this, AppDatabase::class.java, "days.db").build()
        DayRepository(database.dayEntryDao(), scope)
    }

    override fun onCreate() {
        super.onCreate()
        DayClock.dayStartsAtHour = preferences.current.dayCutoffHour.toLong()
        ReminderScheduler.ensureChannel(this)
        ReminderScheduler.syncWithSettings(this, preferences.current)
    }
}
