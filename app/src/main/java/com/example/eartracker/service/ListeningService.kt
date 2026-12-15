package com.example.eartracker.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import com.example.eartracker.monitoring.HeadphoneMonitor
import com.example.eartracker.monitoring.MonitoringSession
import com.example.eartracker.notification.MonitoringNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import com.example.eartracker.data.repository.SessionWriter
import com.example.eartracker.data.settings.MonitoringPreferences
import com.example.eartracker.monitoring.BreakReminderController
import com.example.eartracker.notification.BreakReminderNotification


class ListeningService : Service() {
    companion object {
        const val ACTION_STOP =
            "com.example.eartracker.action.STOP_MONITORING"
    }

    private val scope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var monitor: HeadphoneMonitor
    private lateinit var breakReminders: BreakReminderController
    private var observationJob: Job? = null

    override fun onCreate() {
        super.onCreate()

        monitor = HeadphoneMonitor(applicationContext)

        breakReminders = BreakReminderController(
            scope = scope,
            notification = BreakReminderNotification(applicationContext),
            intervalMinutes = 45L
        )
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        if (intent?.action == ACTION_STOP) {
            MonitoringPreferences(this).enabled = false
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            val notification =
                MonitoringNotification(this).build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    MonitoringNotification.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(
                    MonitoringNotification.NOTIFICATION_ID,
                    notification
                )
            }

            if (observationJob == null) {
                MonitoringSession.beginMonitoring()
                monitor.start()
                breakReminders.start(monitor.state)
                MonitoringPreferences(this).enabled = true

                observationJob = scope.launch {
                    monitor.state.collect { state ->
                        val completed =
                            MonitoringSession.updateHeadphones(state)

                        SessionWriter.save(applicationContext, completed)
                    }
                }
            }
        } catch (error: RuntimeException) {
            Log.e("EarTracker", "Unable to start monitoring", error)

            Toast.makeText(
                this,
                "Monitoring could not start.",
                Toast.LENGTH_LONG
            ).show()

            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        breakReminders.stop()
        scope.cancel()
        monitor.stop()

        val completed = MonitoringSession.finishMonitoring()
        SessionWriter.save(applicationContext, completed)

        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}