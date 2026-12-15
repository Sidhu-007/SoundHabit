package com.example.eartracker.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.eartracker.MainActivity
import com.example.eartracker.R
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat

class BreakReminderNotification(context: Context) {

    private val appContext = context.applicationContext

    private val notificationManager =
        appContext.getSystemService(NotificationManager::class.java)

    companion object {
        const val CHANNEL_ID = "soundhabit_break_reminders"
        const val NOTIFICATION_ID = 1002
    }

    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Break reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders during long headphone connections."
        }

        notificationManager.createNotificationChannel(channel)
    }

    fun build(connectionMinutes: Long): Notification {
        createChannel()

        val openAppIntent = Intent(
            appContext,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val openAppAction = PendingIntent.getActivity(
            appContext,
            2,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val message =
            "Headphones have been connected for $connectionMinutes minutes. " +
                    "Consider taking a short break."

        return Notification.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_monitoring)
            .setContentTitle("Time for a break?")
            .setContentText(message)
            .setStyle(
                Notification.BigTextStyle().bigText(message)
            )
            .setContentIntent(openAppAction)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()
    }
    fun show(connectionMinutes: Long) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createChannel()

        if (!notificationManager.areNotificationsEnabled()) {
            return
        }

        val channel = notificationManager.getNotificationChannel(
            CHANNEL_ID
        )

        if (channel?.importance == NotificationManager.IMPORTANCE_NONE) {
            return
        }

        try {
            notificationManager.notify(
                NOTIFICATION_ID,
                build(connectionMinutes)
            )
        } catch (error: SecurityException) {
            Log.w("EarTracker", "Break notification permission unavailable", error)
        }
    }

    fun cancel() {
        notificationManager.cancel(NOTIFICATION_ID)
    }
}