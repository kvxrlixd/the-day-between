package io.github.kvxrlixd.thedaybetween.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object TaskReminderScheduler {
    const val CHANNEL_ID = "task_reminders"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Task reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Reminders for tasks you set inside The Day Between"
        }
        manager.createNotificationChannel(channel)
    }

    fun requestCodeFor(id: String): Int = 3000 + (id.hashCode() and 0x0FFFFFFF)

    fun notifIdFor(id: String): Int = 4000 + (id.hashCode() and 0x0FFFFFFF)

    fun schedule(context: Context, reminder: TaskReminder) {
        if (!reminder.enabled) {
            cancel(context, reminder.id)
            return
        }
        ensureChannel(context)
        val triggerAt = TaskReminderStore.nextTriggerMillis(reminder)
        setAlarm(context, triggerAt, buildPendingIntent(context, reminder.id, snoozeFire = false))
    }

    fun scheduleSnooze(context: Context, id: String, minutes: Int = 15) {
        ensureChannel(context)
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        setAlarm(context, triggerAt, buildPendingIntent(context, id, snoozeFire = true))
    }

    fun cancel(context: Context, id: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context, id, snoozeFire = false))
    }

    fun rescheduleAll(context: Context, reminders: List<TaskReminder>) {
        reminders.forEach { r ->
            if (r.enabled) schedule(context, r) else cancel(context, r.id)
        }
    }

    private fun setAlarm(context: Context, triggerAt: Long, pi: PendingIntent) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun buildPendingIntent(context: Context, id: String, snoozeFire: Boolean): PendingIntent {
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = TaskReminderReceiver.ACTION_FIRE
            putExtra(TaskReminderReceiver.EXTRA_ID, id)
            putExtra(TaskReminderReceiver.EXTRA_SNOOZE_FIRE, snoozeFire)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(id) + if (snoozeFire) 1 else 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
