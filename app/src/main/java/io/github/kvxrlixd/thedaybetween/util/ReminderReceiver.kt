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
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? DayBetweenApp ?: return
        val settings = app.preferences.current
        DayClock.dayStartsAtHour = settings.dayCutoffHour.toLong()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent?.action) {
            ACTION_SNOOZE -> {
                ReminderScheduler.scheduleSnooze(context, 60)
                manager.cancel(ReminderScheduler.NOTIFICATION_ID)
                return
            }

            ACTION_QUICK_MOOD -> {
                val mood = intent.getIntExtra(EXTRA_MOOD, 0).takeIf { it in 1..5 } ?: return
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val todayIso = DayClock.today().toString()
                        val existing = app.repository.get(todayIso) ?: DayEntry(date = todayIso)
                        app.repository.save(existing.copy(mood = mood, updatedAt = System.currentTimeMillis()))
                        manager.cancel(ReminderScheduler.NOTIFICATION_ID)
                    } finally {
                        pending.finish()
                    }
                }
                return
            }
        }

        val isSnoozeFire = intent?.getBooleanExtra(EXTRA_SNOOZE_FIRE, false) == true
        if (!isSnoozeFire) {
            if (settings.reminderEnabled) {
                ReminderScheduler.schedule(context, settings.reminderHour, settings.reminderMinute)
            } else {
                return
            }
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
        const val ACTION_FIRE = "io.github.kvxrlixd.thedaybetween.ACTION_REMINDER_FIRE"
        const val ACTION_SNOOZE = "io.github.kvxrlixd.thedaybetween.ACTION_REMINDER_SNOOZE"
        const val ACTION_QUICK_MOOD = "io.github.kvxrlixd.thedaybetween.ACTION_QUICK_MOOD"
        const val EXTRA_TEST = "extra_test"
        const val EXTRA_SNOOZE_FIRE = "extra_snooze_fire"
        const val EXTRA_MOOD = "extra_mood"

        private val prompts = listOf(
            "Take a minute to save a line before you forget.",
            "Pick a mood or write one quick thing from today.",
            "What stood out most today?",
            "Before the day ends, drop a short note here.",
        )

        fun showNotification(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            ReminderScheduler.ensureChannel(context)
            val body = prompts[Math.floorMod(DayClock.today().toEpochDay().toInt(), prompts.size)]

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                2002,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val snoozePi = PendingIntent.getBroadcast(
                context,
                2010,
                Intent(context, ReminderReceiver::class.java).apply { action = ACTION_SNOOZE },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val roughPi = quickMoodPi(context, 2011, 1)
            val okayPi = quickMoodPi(context, 2012, 3)
            val greatPi = quickMoodPi(context, 2013, 5)
            val blankIcon = Icon.createWithResource(context, R.drawable.ic_stat_day)

            val builder = Notification.Builder(context, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_day)
                .setContentTitle("How was your day?")
                .setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .addAction(Notification.Action.Builder(blankIcon, "Snooze 1h", snoozePi).build())
                .addAction(Notification.Action.Builder(blankIcon, "Okay", okayPi).build())
                .addAction(Notification.Action.Builder(blankIcon, "Great", greatPi).build())

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(ReminderScheduler.NOTIFICATION_ID, builder.build())
            // Keep roughPi unused-warning free? Actually let's use Snooze / Okay / Great (3 actions max on Android!)
            @Suppress("UNUSED_VARIABLE")
            val _keep = roughPi
        }

        private fun quickMoodPi(context: Context, requestCode: Int, mood: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                requestCode,
                Intent(context, ReminderReceiver::class.java).apply {
                    action = ACTION_QUICK_MOOD
                    putExtra(EXTRA_MOOD, mood)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
    }
}
