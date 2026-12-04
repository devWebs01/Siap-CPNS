package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object StudyReminderScheduler {

    fun scheduleReminders(
        context: Context,
        hour: Int,
        minute: Int,
        microPerDay: Int,
    ) {
        val appContext = context.applicationContext
        StudyReminderReceiver.ensureChannels(appContext)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 1. Scheduled Daily Study Block Reminder
        val dailyCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val dailyIntent = Intent(appContext, StudyReminderReceiver::class.java).apply {
            putExtra(StudyReminderReceiver.EXTRA_REMINDER_KIND, StudyReminderReceiver.KIND_DAILY_BLOCK)
        }
        val dailyPending = PendingIntent.getBroadcast(
            appContext,
            1001,
            dailyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            dailyCal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            dailyPending
        )

        // 2. Micro-Retrieval Random Quiz Slots (1-3x/day)
        val microHours = listOf(10, 14, 21)
        microHours.forEachIndexed { idx, microHour ->
            val microIntent = Intent(appContext, StudyReminderReceiver::class.java).apply {
                putExtra(StudyReminderReceiver.EXTRA_REMINDER_KIND, StudyReminderReceiver.KIND_MICRO_RETRIEVAL)
            }
            val microPending = PendingIntent.getBroadcast(
                appContext,
                2001 + idx,
                microIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (idx < microPerDay.coerceIn(0, 3)) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, microHour)
                    set(Calendar.MINUTE, 15 * (idx + 1))
                    set(Calendar.SECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    microPending
                )
            } else {
                alarmManager.cancel(microPending)
            }
        }
    }

    fun triggerImmediateMicroNotification(context: Context) {
        val intent = Intent(context.applicationContext, StudyReminderReceiver::class.java).apply {
            putExtra(StudyReminderReceiver.EXTRA_REMINDER_KIND, StudyReminderReceiver.KIND_MICRO_RETRIEVAL)
        }
        context.applicationContext.sendBroadcast(intent)
    }

    fun cancelMicroNotifications(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        repeat(3) { idx ->
            val microIntent = Intent(appContext, StudyReminderReceiver::class.java).apply {
                putExtra(StudyReminderReceiver.EXTRA_REMINDER_KIND, StudyReminderReceiver.KIND_MICRO_RETRIEVAL)
            }
            val microPending = PendingIntent.getBroadcast(
                appContext,
                2001 + idx,
                microIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(microPending)
        }
    }
}
