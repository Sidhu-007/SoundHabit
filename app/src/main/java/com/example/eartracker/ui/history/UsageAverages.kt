package com.example.eartracker.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eartracker.data.entity.ListeningSession
import com.example.eartracker.stats.UsageCalculator
import com.example.eartracker.stats.UsageSummary
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun UsageAverages(
    sessions: List<ListeningSession>,
    selectedDate: LocalDate,
    zone: ZoneId
) {
    val today = LocalDate.now(zone)

    val weekStart = selectedDate.minusDays(
        selectedDate.dayOfWeek.value.toLong() - 1L
    )
    val weekEnd = weekStart.plusDays(6)

    val monthStart = selectedDate.withDayOfMonth(1)
    val monthEnd = selectedDate.withDayOfMonth(
        selectedDate.lengthOfMonth()
    )

    val weekly = remember(sessions, weekStart, today, zone) {
        UsageCalculator.summaryForRange(
            sessions,
            weekStart,
            weekEnd,
            today,
            zone
        )
    }

    val monthly = remember(sessions, monthStart, today, zone) {
        UsageCalculator.summaryForRange(
            sessions,
            monthStart,
            monthEnd,
            today,
            zone
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PeriodUsageCard(
            title = "Weekly usage",
            start = weekStart,
            end = minOf(weekEnd, today),
            summary = weekly
        )

        PeriodUsageCard(
            title = "Monthly usage",
            start = monthStart,
            end = minOf(monthEnd, today),
            summary = monthly
        )


    }
} // End of UsageAverages

@Composable
private fun PeriodUsageCard(
    title: String,
    start: LocalDate,
    end: LocalDate,
    summary: UsageSummary
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    }

    val hasElapsedDays = summary.dayCount > 0L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = if (hasElapsedDays) {
                        "${start.format(dateFormatter)} – " +
                                end.format(dateFormatter)
                    } else {
                        "No elapsed days"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = if (hasElapsedDays) {
                            formatHistoryDuration(summary.totalMs)
                        } else {
                            "—"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Daily average",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = if (hasElapsedDays) {
                            formatHistoryDuration(summary.averageMs)
                        } else {
                            "—"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            if (hasElapsedDays) {
                val dayLabel = if (summary.dayCount == 1L) {
                    "day"
                } else {
                    "days"
                }

                Text(
                    text = "Across ${summary.dayCount} calendar $dayLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
} // End of PeriodUsageCard