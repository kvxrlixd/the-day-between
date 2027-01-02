package io.github.kvxrlixd.thedaybetween.util

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import io.github.kvxrlixd.thedaybetween.DayBetweenApp
import io.github.kvxrlixd.thedaybetween.MainActivity
import io.github.kvxrlixd.thedaybetween.R

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? DayBetweenApp ?: return
        val id = intent?.getStringExtra(EXTRA_ID) ?: return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent.action) {
            ACTION_SNOOZE -> {
                TaskReminderScheduler.scheduleSnooze(context, id, 15)
                manager.cancel(TaskReminderScheduler.notifIdFor(id))
                return
            }

            ACTION_DONE -> {
                val r = app.taskReminderStore.current.firstOrNull { it.id == id }
                if (r != null && r.repeat == RepeatMode.ONCE) {
                    app.taskReminderStore.setEnabled(id, false)
                    TaskReminderScheduler.cancel(context, id)
                }
                manager.cancel(TaskReminderScheduler.notifIdFor(id))
                return
            }
        }

        val reminder = app.taskReminderStore.current.firstOrNull { it.id == id } ?: return
        val isSnoozeFire = intent.getBooleanExtra(EXTRA_SNOOZE_FIRE, false)

        if (!isSnoozeFire) {
            if (reminder.repeat == RepeatMode.ONCE) {
                app.taskReminderStore.setEnabled(id, false)
            } else if (reminder.enabled) {
                TaskReminderScheduler.schedule(context, reminder)
            }
        }

        showNotification(context, reminder)
    }

    companion object {
        const val ACTION_FIRE = "io.github.kvxrlixd.thedaybetween.TASK_FIRE"
        const val ACTION_SNOOZE = "io.github.kvxrlixd.thedaybetween.TASK_SNOOZE"
        const val ACTION_DONE = "io.github.kvxrlixd.thedaybetween.TASK_DONE"
        const val EXTRA_ID = "task_id"
        const val EXTRA_SNOOZE_FIRE = "task_snooze_fire"

        private fun showNotification(context: Context, reminder: TaskReminder) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            TaskReminderScheduler.ensureChannel(context)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPi = PendingIntent.getActivity(
                context,
                TaskReminderScheduler.notifIdFor(reminder.id),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val snoozePi = PendingIntent.getBroadcast(
                context,
                TaskReminderScheduler.requestCodeFor(reminder.id) + 2,
                Intent(context, TaskReminderReceiver::class.java).apply {
                    action = ACTION_SNOOZE
                    putExtra(EXTRA_ID, reminder.id)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val donePi = PendingIntent.getBroadcast(
                context,
                TaskReminderScheduler.requestCodeFor(reminder.id) + 3,
                Intent(context, TaskReminderReceiver::class.java).apply {
                    action = ACTION_DONE
                    putExtra(EXTRA_ID, reminder.id)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val icon = Icon.createWithResource(context, R.drawable.ic_stat_day)
            val body = reminder.note.ifBlank { "Reminder for ${reminder.formattedTime(false)}" }
            val notification = Notification.Builder(context, TaskReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_day)
                .setContentTitle(reminder.title)
                .setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .setContentIntent(contentPi)
                .setAutoCancel(true)
                .addAction(Notification.Action.Builder(icon, "Snooze 15m", snoozePi).build())
                .addAction(Notification.Action.Builder(icon, "Done", donePi).build())
                .build()

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(TaskReminderScheduler.notifIdFor(reminder.id), notification)
        }
    }
}
