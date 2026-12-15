package com.example.eartracker.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eartracker.model.ConnectedAudioDevice
import com.example.eartracker.model.HeadphoneType

@Composable
fun ConnectedDevicesCard(
    devices: List<ConnectedAudioDevice>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Detected audio outputs",
                style = MaterialTheme.typography.titleMedium
            )

            if (devices.isEmpty()) {
                Text(
                    text = "No supported audio devices detected.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                devices.forEach { device ->
                    val typeLabel = when (device.type) {
                        HeadphoneType.BLUETOOTH -> "Bluetooth"
                        HeadphoneType.WIRED -> "Wired"
                        HeadphoneType.USB -> "USB"
                        HeadphoneType.UNKNOWN -> "Audio device"
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}