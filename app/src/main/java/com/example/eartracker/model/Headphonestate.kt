package com.example.eartracker.model

enum class ConnectionStatus {
    NOT_CHECKED,
    CONNECTED,
    DISCONNECTED
}

enum class HeadphoneType {
    BLUETOOTH,
    WIRED,
    USB,
    UNKNOWN
}

data class HeadphoneState(
    val connectionStatus: ConnectionStatus =
        ConnectionStatus.NOT_CHECKED,
    val deviceType: HeadphoneType = HeadphoneType.UNKNOWN,
    val deviceName: String? = null,
    val availableDevices: List<ConnectedAudioDevice> = emptyList()
)