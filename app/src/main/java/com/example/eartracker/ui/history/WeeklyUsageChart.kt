package com.example.eartracker.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.eartracker.data.entity.ListeningSession
import com.example.eartracker.stats.UsageCalculator
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WeeklyUsageChart(
    sessions: List<ListeningSession>,
    selectedDate: LocalDate,
    zone: ZoneId,
    onDateSelected: (LocalDate) -> Unit
) {
    val today = LocalDate.now(zone)

    val weekStart = selectedDate.minusDays(
        selectedDate.dayOfWeek.value.toLong() - 1L
    )

    val dates = remember(weekStart) {
        List(7) { index ->
            weekStart.plusDays(index.toLong())
        }
    }

    val totals = remember(sessions, dates, zone, today) {
        dates.map { date ->
            if (date > today) {
                0L
            } else {
                UsageCalculator.totalForDay(
                    sessions = sessions,
                    date = date,
                    zone = zone
                )
            }
        }
    }

    val scaleMax = (totals.maxOrNull() ?: 0L)
        .coerceAtLeast(60_000L)

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("d MMM")
    }

    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Weekly connections",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "${dates.first().format(dateFormatter)} – " +
                        dates.last().format(dateFormatter),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Chart maximum: ${formatHistoryDuration(scaleMax)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dates.forEachIndexed { index, date ->
                    val total = totals[index]
                    val isFuture = date > today
                    val isSelected = date == selectedDate
                    val fraction = total.toFloat() / scaleMax.toFloat()

                    val barColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                enabled = !isFuture,
                                onClick = { onDateSelected(date) }
                            )
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (isFuture) {
                                    "$date, future date"
                                } else {
                                    "$date, ${formatHistoryDuration(total)}"
                                }
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (total > 0L) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height((120f * fraction).dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(barColor)
                                )
                            }
                        }

                        Text(
                            text = dayLabels[index],
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Text(
                            text = if (isFuture) "—" else date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Text(
                text = if (totals.all { it == 0L }) {
                    "No connections recorded this week."
                } else {
                    "Tap a day to see its total below."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}