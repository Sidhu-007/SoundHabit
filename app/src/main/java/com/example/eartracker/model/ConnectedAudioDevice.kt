package com.example.eartracker.model

data class ConnectedAudioDevice(
    val runtimeId: Int,
    val name: String,
    val type: HeadphoneType
)