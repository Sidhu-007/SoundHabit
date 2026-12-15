package com.example.eartracker.monitoring

import android.content.Context
import android.media.AudioManager
import kotlin.math.roundToInt

class MediaVolumeReader(context: Context) {

    private val audioManager =
        context.applicationContext
            .getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun readPercentage(): Int? {
        val maximum = audioManager.getStreamMaxVolume(
            AudioManager.STREAM_MUSIC
        )

        if (maximum <= 0) {
            return null
        }

        val current = audioManager.getStreamVolume(
            AudioManager.STREAM_MUSIC
        )

        return (current.toDouble() / maximum * 100)
            .roundToInt()
            .coerceIn(0, 100)
    }
}