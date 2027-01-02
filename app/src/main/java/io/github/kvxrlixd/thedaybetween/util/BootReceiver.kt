package io.github.kvxrlixd.thedaybetween.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.kvxrlixd.thedaybetween.DayBetweenApp

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED
        ) {
            val app = context.applicationContext as? DayBetweenApp ?: return
            ReminderScheduler.syncWithSettings(context, app.preferences.current)
            TaskReminderScheduler.rescheduleAll(context, app.taskReminderStore.current)
        }
    }
}
