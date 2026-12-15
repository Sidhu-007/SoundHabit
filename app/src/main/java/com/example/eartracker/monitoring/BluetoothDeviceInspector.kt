package com.example.eartracker.monitoring

import android.Manifest
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

class BluetoothDeviceInspector(context: Context) {

    private val appContext = context.applicationContext

    fun readReport(): String {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return "Nearby devices permission is required for this check."
        }

        return try {
            val manager = appContext.getSystemService(
                BluetoothManager::class.java
            )

            val adapter = manager?.adapter
                ?: return "Bluetooth is unavailable on this device."

            if (!adapter.isEnabled) {
                return "Turn Bluetooth on, then check again."
            }

            val devices = adapter.bondedDevices

            if (devices.isEmpty()) {
                return "No paired Bluetooth devices found."
            }

            devices.map { device ->
                val name = device.name
                    ?.takeIf { it.isNotBlank() }
                    ?: "Unnamed device"

                val category = when (
                    device.bluetoothClass?.deviceClass
                ) {
                    BluetoothClass.Device.AUDIO_VIDEO_HEADPHONES ->
                        "Headphones"

                    BluetoothClass.Device.AUDIO_VIDEO_WEARABLE_HEADSET ->
                        "Wearable headset"

                    BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER ->
                        "Speaker"

                    BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO ->
                        "Car audio"

                    BluetoothClass.Device.AUDIO_VIDEO_HANDSFREE ->
                        "Hands-free device — type uncertain"

                    else ->
                        "Unknown"
                }

                "$name\nReported type: $category"
            }
                .sorted()
                .joinToString("\n\n")
        } catch (error: SecurityException) {
            "Bluetooth permission is unavailable. Check app permissions."
        }
    }
}