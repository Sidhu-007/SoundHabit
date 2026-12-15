package com.example.eartracker.data.settings

import android.content.Context

class MonitoringPreferences(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "monitoring_settings",
            Context.MODE_PRIVATE
        )

    var enabled: Boolean
        get() = preferences.getBoolean("enabled", false)
        set(value) {
            preferences.edit()
                .putBoolean("enabled", value)
                .apply()
        }
}