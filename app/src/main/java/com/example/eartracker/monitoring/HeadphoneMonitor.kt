package com.example.eartracker.monitoring

import android.content.Context
import com.example.eartracker.model.ConnectedAudioDevice
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.MainThread
import com.example.eartracker.model.ConnectionStatus
import com.example.eartracker.model.HeadphoneState
import com.example.eartracker.model.HeadphoneType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HeadphoneMonitor(context: Context) {

    private val audioManager =
        context.applicationContext
            .getSystemService(AudioManager::class.java)

    private val _state = MutableStateFlow(HeadphoneState())
    val state: StateFlow<HeadphoneState> = _state.asStateFlow()

    private var started = false

    private val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(
            addedDevices: Array<out AudioDeviceInfo>
        ) {
            refreshState()
        }

        override fun onAudioDevicesRemoved(
            removedDevices: Array<out AudioDeviceInfo>
        ) {
            refreshState()
        }
    }

    @MainThread
    fun start() {
        if (started) return

        audioManager.registerAudioDeviceCallback(
            callback,
            Handler(Looper.getMainLooper())
        )

        started = true
        refreshState()
    }

    @MainThread
    fun stop() {
        if (!started) return

        started = false
        audioManager.unregisterAudioDeviceCallback(callback)
        _state.value = HeadphoneState()
    }

    private fun refreshState() {
        if (!started) return

        val candidates = audioManager
            .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .filter { classify(it) != HeadphoneType.UNKNOWN }
            .sortedBy { it.id }

        val availableDevices = candidates.map { device ->
            ConnectedAudioDevice(
                runtimeId = device.id,
                name = device.productName
                    .toString()
                    .trim()
                    .ifBlank { "Unnamed audio device" },
                type = classify(device)
            )
        }

        val device = candidates.firstOrNull()

        _state.value = if (device == null) {
            HeadphoneState(
                connectionStatus = ConnectionStatus.DISCONNECTED,
                availableDevices = availableDevices
            )
        } else {
            HeadphoneState(
                connectionStatus = ConnectionStatus.CONNECTED,
                deviceType = classify(device),
                deviceName = device.productName
                    .toString()
                    .trim()
                    .takeIf { it.isNotEmpty() },
                availableDevices = availableDevices
            )
        }
    }

    private fun classify(device: AudioDeviceInfo): HeadphoneType {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            device.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        ) {
            return HeadphoneType.BLUETOOTH
        }

        return when (device.type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO ->
                HeadphoneType.BLUETOOTH

            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES ->
                HeadphoneType.WIRED

            AudioDeviceInfo.TYPE_USB_HEADSET ->
                HeadphoneType.USB

            else -> HeadphoneType.UNKNOWN
        }
    }
}