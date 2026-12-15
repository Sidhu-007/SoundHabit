package com.example.eartracker.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.eartracker.stats.UsageCalculator
import java.time.LocalDate

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofLocalizedDateTime(
            FormatStyle.MEDIUM,
            FormatStyle.SHORT
        )
    }
    var selectedDateText by rememberSaveable {
        mutableStateOf(LocalDate.now().toString())
    }

    val selectedDate = LocalDate.parse(selectedDateText)
    var showConnections by rememberSaveable(selectedDateText) {
        mutableStateOf(false)
    }
    val zone = ZoneId.systemDefault()
    val selectedSessions = remember(
        state.sessions,
        selectedDate,
        zone
    ) {
        state.sessions.filter { session ->
            UsageCalculator.totalForDay(
                sessions = listOf(session),
                date = selectedDate,
                zone = zone
            ) > 0L
        }
    }

    val dailyTotalMs = remember(
        state.sessions,
        selectedDate,
        zone
    ) {
        UsageCalculator.totalForDay(
            sessions = state.sessions,
            date = selectedDate,
            zone = zone
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Session history",
                style = MaterialTheme.typography.headlineLarge
            )
        }
        if (!state.isLoading && state.error == null) {
            item {
                WeeklyUsageChart(
                    sessions = state.sessions,
                    selectedDate = selectedDate,
                    zone = zone,
                    onDateSelected = { date ->
                        selectedDateText = date.toString()
                    }
                )
            }

            item {
                UsageCalendar(
                    sessions = state.sessions,
                    selectedDate = selectedDate,
                    zone = zone,
                    onDateSelected = { date ->
                        selectedDateText = date.toString()
                    }
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Daily connection time",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = selectedDate.format(
                                DateTimeFormatter.ofLocalizedDate(
                                    FormatStyle.MEDIUM
                                )
                            )
                        )

                        Text(
                            text = formatHistoryDuration(dailyTotalMs),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    selectedDateText = selectedDate
                                        .minusDays(1)
                                        .toString()
                                }
                            ) {
                                Text("Previous")
                            }

                            TextButton(
                                onClick = {
                                    selectedDateText = LocalDate.now().toString()
                                }
                            ) {
                                Text("Today")
                            }

                            TextButton(
                                enabled = selectedDate < LocalDate.now(),
                                onClick = {
                                    selectedDateText = selectedDate
                                        .plusDays(1)
                                        .toString()
                                }
                            ) {
                                Text("Next")
                            }
                        }
                        TextButton(
                            onClick = {
                                showConnections = !showConnections
                            },
                            enabled = selectedSessions.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when {
                                    selectedSessions.isEmpty() -> "No connections recorded"
                                    showConnections -> "Hide connections"
                                    else -> "View connections (${selectedSessions.size})"
                                }
                            )
                        }
                    }
                }
            }
        }
        if (!state.isLoading && state.error == null) {
            item {
                UsageAverages(
                    sessions = state.sessions,
                    selectedDate = selectedDate,
                    zone = zone
                )
            }
        }
        when {
            state.isLoading -> {
                item {
                    Text("Loading history…")
                }

            }

            state.error != null -> {
                item {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            selectedSessions.isEmpty() -> {
                item {
                    Text("No completed sessions for this day.")
                }
            }

            showConnections -> {
                items(
                    items = selectedSessions,
                    key = { it.id }
                ) { session ->
                    val startedAt = Instant
                        .ofEpochMilli(session.startedAtEpochMs)
                        .atZone(ZoneId.systemDefault())
                        .format(dateFormatter)
                    val selectedDayMs = UsageCalculator.totalForDay(
                        sessions = listOf(session),
                        date = selectedDate,
                        zone = zone
                    )


                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = session.deviceName
                                    ?: "Unnamed audio device"
                                    ,style = MaterialTheme.typography.titleMedium
                            )

                            val deviceTypeLabel = when (session.deviceType) {
                                "BLUETOOTH" -> "Bluetooth"
                                "WIRED" -> "Wired"
                                "USB" -> "USB"
                                else -> "Audio device"
                            }

                            Text(
                                text = deviceTypeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "Started $startedAt",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = "Connection time · " + selectedDate.format(
                                    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                                ),
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = formatHistoryDuration(selectedDayMs),
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    }
                }
            }
        }
    }
}