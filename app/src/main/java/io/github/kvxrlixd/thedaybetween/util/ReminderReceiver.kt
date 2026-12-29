package io.github.kvxrlixd.thedaybetween.util

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import io.github.kvxrlixd.thedaybetween.DayBetweenApp
import io.github.kvxrlixd.thedaybetween.MainActivity
import io.github.kvxrlixd.thedaybetween.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? DayBetweenApp ?: return
        val settings = app.preferences.current

        // Always schedule the next day's reminder using the current local time zone.
        if (settings.reminderEnabled) {
            ReminderScheduler.schedule(context, settings.reminderHour, settings.reminderMinute)
        } else {
            return
        }

        val isTest = intent?.getBooleanExtra(EXTRA_TEST, false) == true
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (!isTest && settings.skipIfLogged) {
                    val todayEntry = app.repository.get(DayClock.today().toString())
                    if (todayEntry != null && !todayEntry.isEmpty) return@launch
                }
                showNotification(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_TEST = "extra_test"

        fun showNotification(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            ReminderScheduler.ensureChannel(context)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                2002,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val notification = Notification.Builder(context, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_day)
                .setContentTitle("How was your day?")
                .setContentText("Take a minute to save a line before you forget.")
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build()

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(ReminderScheduler.NOTIFICATION_ID, notification)
        }
    }
}
