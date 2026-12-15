package com.example.eartracker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.eartracker.data.settings.MonitoringPreferences
import com.example.eartracker.service.ListeningService

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        if (!MonitoringPreferences(context).enabled) {
            return
        }

        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, ListeningService::class.java)
            )
        } catch (error: RuntimeException) {
            Log.e(
                "EarTracker",
                "Could not resume monitoring after reboot",
                error
            )
        }
    }
}