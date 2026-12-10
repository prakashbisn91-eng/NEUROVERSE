package com.neuroverse.app.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

object ReminderHelper {
    private const val CHANNEL_ID = "neuroverse_daily_reminder"

    fun sendLocalStudyReminder(context: Context, streakDays: Int, reminderHour: Int): Boolean {
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "NEUROVERSE Daily Study Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily Brain Training & English Mastery streak reminders"
                }
                nm.createNotificationChannel(channel)
            }
            val notif = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("NEUROVERSE • Keep Your ${streakDays}-Day Streak Alive!")
                .setContentText("Your daily 10-min Brain + English Boss Challenge is ready (Scheduled: ${reminderHour}:00).")
                .setAutoCancel(true)
                .build()
            nm.notify(1050, notif)
            true
        } catch (_: Exception) {
            false
        }
    }
}
