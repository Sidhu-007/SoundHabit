package com.example.eartracker.ui.dashboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.eartracker.monitoring.BluetoothDeviceInspector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BluetoothDeviceCheckCard() {
    val context = LocalContext.current

    val inspector = remember(context) {
        BluetoothDeviceInspector(context.applicationContext)
    }

    val scope = rememberCoroutineScope()

    var report by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    val readDevices: () -> Unit = {
        scope.launch {
            loading = true

            try {
                report = withContext(Dispatchers.IO) {
                    inspector.readReport()
                }
            } finally {
                loading = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            readDevices()
        } else {
            report =
                "Permission not granted. Existing monitoring is unchanged."
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Bluetooth device check",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Allow Nearby devices to read the types " +
                        "reported by your paired Bluetooth devices.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                onClick = {
                    val needsPermission =
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.BLUETOOTH_CONNECT
                                ) != PackageManager.PERMISSION_GRANTED

                    if (needsPermission) {
                        permissionLauncher.launch(
                            Manifest.permission.BLUETOOTH_CONNECT
                        )
                    } else {
                        readDevices()
                    }
                }
            ) {
                Text(
                    if (loading) "Checking…" else "Check device types"
                )
            }

            if (report.isNotBlank()) {
                Text(
                    text = report,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Paired devices may be disconnected. " +
                        "Reported types are not always accurate.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}