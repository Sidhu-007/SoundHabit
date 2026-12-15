package com.example.eartracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listening_sessions")
data class ListeningSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long,
    val durationMs: Long,

    val deviceType: String,
    val deviceName: String? = null
)