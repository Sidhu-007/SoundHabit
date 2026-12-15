package com.example.eartracker.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.eartracker.MainActivity
import com.example.eartracker.R
import android.graphics.drawable.Icon
import com.example.eartracker.service.ListeningService

class MonitoringNotification(context: Context) {

    private val appContext = context.applicationContext

    private val notificationManager =
        appContext.getSystemService(NotificationManager::class.java)

    companion object {
        const val CHANNEL_ID = "earphone_monitoring"
        const val NOTIFICATION_ID = 1001
    }

    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Earphone monitoring",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Status of an ongoing headphone connection session."
        }

        notificationManager.createNotificationChannel(channel)
    }

    fun build(): Notification {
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
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(
            appContext,
            ListeningService::class.java
        ).apply {
            action = ListeningService.ACTION_STOP
        }

        val stopAction = PendingIntent.getService(
            appContext,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_monitoring)
            .setContentTitle(
                appContext.getString(R.string.monitoring_title)
            )            .setContentText(
                "Monitoring enabled. Waiting for headphone connection changes."
            )            .setContentIntent(openAppAction)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(
                        appContext,
                        R.drawable.ic_monitoring
                    ),
                    "Stop",
                    stopAction
                ).build()
            )
            .build()
    }
}