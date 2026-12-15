package com.example.eartracker.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.eartracker.R
import com.example.eartracker.model.ConnectionStatus
import com.example.eartracker.model.HeadphoneState
import com.example.eartracker.model.HeadphoneType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.eartracker.stats.UsageCalculator
import com.example.eartracker.ui.history.WeeklyUsageChart
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import android.content.Intent
import android.provider.Settings
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import com.example.eartracker.notification.MonitoringNotification

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    state: HeadphoneState,
    elapsedMs: Long,
    todayUsage: TodayUsageState,
    volumePercent: Int?,
    isMonitoring: Boolean,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit
) {
    val context = LocalContext.current
    val isConnected =
        state.connectionStatus == ConnectionStatus.CONNECTED

    val connectionText = when (state.connectionStatus) {
        ConnectionStatus.NOT_CHECKED -> "Not checked yet"
        ConnectionStatus.CONNECTED -> "Connected"
        ConnectionStatus.DISCONNECTED -> "Disconnected"
    }

    val typeText = when (state.deviceType) {
        HeadphoneType.BLUETOOTH -> "Bluetooth"
        HeadphoneType.WIRED -> "Wired"
        HeadphoneType.USB -> "USB"
        HeadphoneType.UNKNOWN -> "Unknown"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge
        )

        TodayUsageCard(usage = todayUsage)
        val today = todayUsage.date

        if (
            today != null &&
            todayUsage.totalMs != null &&
            todayUsage.error == null
        ) {
            var chartDateText by rememberSaveable(today.toString()) {
                mutableStateOf(today.toString())
            }

            val chartDate = LocalDate.parse(chartDateText)

            val selectedDayMs = remember(
                todayUsage.chartSessions,
                chartDate,
                todayUsage.zone
            ) {
                UsageCalculator.totalForDay(
                    sessions = todayUsage.chartSessions,
                    date = chartDate,
                    zone = todayUsage.zone
                )
            }

            val dateLabel = chartDate.format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeeklyUsageChart(
                    sessions = todayUsage.chartSessions,
                    selectedDate = chartDate,
                    zone = todayUsage.zone,
                    onDateSelected = { date ->
                        chartDateText = date.toString()
                    }
                )

                Text(
                    text = "$dateLabel · " +
                            formatDashboardDuration(selectedDayMs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                    text = "Headphones",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = connectionText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isConnected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                if (isConnected) {
                    Text(
                        text = state.deviceName
                            ?.takeIf { it.isNotBlank() }
                            ?: "Device name unavailable"
                    )

                    Text(
                        text = typeText,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Media volume setting: " +
                                (volumePercent?.let { "$it%" }
                                    ?: "Unavailable")
                    )
                } else {
                    Text(
                        text = if (isMonitoring) {
                            "Connect headphones to begin a session."
                        } else {
                            "Enable monitoring to check your headphones."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text = if (isConnected) {
                        "Current connection: ${formatDashboardDuration(elapsedMs)}"
                    } else {
                        "Last connection: ${formatDashboardDuration(elapsedMs)}"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isMonitoring) {
                    "Monitoring is on"
                } else {
                    "Monitoring is off"
                },
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = if (isMonitoring) {
                    "Sessions start and end with headphone connections."
                } else {
                    "Start monitoring to track headphone connections."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (isMonitoring) {
                        onStopMonitoring()
                    } else {
                        onStartMonitoring()
                    }
                }
            ) {
                Text(
                    text = if (isMonitoring) {
                        "Stop monitoring"
                    } else {
                        "Start monitoring"
                    }
                )
            }

            TextButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    MonitoringNotification(context).createChannel()

                    val intent = Intent(
                        Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS
                    ).apply {
                        putExtra(
                            Settings.EXTRA_APP_PACKAGE,
                            context.packageName
                        )
                        putExtra(
                            Settings.EXTRA_CHANNEL_ID,
                            MonitoringNotification.CHANNEL_ID
                        )
                    }

                    context.startActivity(intent)
                }
            ) {
                Text("Hide monitoring notification")
            }

            Text(
                text = "Turn off Earphone monitoring in the settings that open.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayUsageCard(usage: TodayUsageState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Today's connection time",
                style = MaterialTheme.typography.titleMedium
            )

            usage.date?.let { date ->
                Text(
                    text = date.toString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            val totalMs = usage.totalMs
            val error = usage.error

            when {
                error != null -> {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                totalMs == null -> {
                    Text("Loading today's total…")
                }

                else -> {
                    Text(
                        text = formatDashboardDuration(totalMs),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Includes the active session",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

private fun formatDashboardDuration(milliseconds: Long): String {
    val safeMs = milliseconds.coerceAtLeast(0L)

    if (safeMs == 0L) {
        return "0 min"
    }

    if (safeMs < 60_000L) {
        return "<1 min"
    }

    val totalMinutes = safeMs / 60_000L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "$minutes min"
    }
}