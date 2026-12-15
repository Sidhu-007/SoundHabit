package com.example.eartracker.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.eartracker.data.entity.ListeningSession
import com.example.eartracker.stats.UsageCalculator
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.ui.text.style.TextAlign
@Composable
fun UsageCalendar(
    sessions: List<ListeningSession>,
    selectedDate: LocalDate,
    zone: ZoneId,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val month = YearMonth.from(selectedDate)
    val today = LocalDate.now(zone)

    val totals = remember(sessions, month, zone) {
        (1..month.lengthOfMonth()).associate { day ->
            val date = month.atDay(day)
            date to UsageCalculator.totalForDay(
                sessions,
                date,
                zone
            )
        }
    }

    val firstDayOffset = month.atDay(1).dayOfWeek.value - 1
    val rowCount = (firstDayOffset + month.lengthOfMonth() + 6) / 7

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = month.format(
                DateTimeFormatter.ofPattern("MMMM yyyy")
            ),
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = {
                    onDateSelected(month.minusMonths(1).atDay(1))
                }
            ) {
                Text("Previous month")
            }

            TextButton(
                enabled = month < YearMonth.from(today),
                onClick = {
                    onDateSelected(month.plusMonths(1).atDay(1))
                }
            ) {
                Text("Next month")
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S")
                .forEach { label ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(label)
                    }
                }
        }

        repeat(rowCount) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val dayNumber =
                        row * 7 + column - firstDayOffset + 1

                    if (dayNumber !in 1..month.lengthOfMonth()) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val date = month.atDay(dayNumber)
                        val isFuture = date > today
                        val isSelected = date == selectedDate
                        val totalMs = totals[date] ?: 0L

                        val totalMinutes = totalMs / 60_000L

                        val usageLabel = when {
                            isFuture -> "—"
                            totalMs == 0L -> "0m"
                            totalMs < 60_000L -> "<1m"
                            totalMinutes < 60L -> "${totalMinutes}m"
                            else -> {
                                val hours = totalMinutes / 60
                                val minutes = totalMinutes % 60
                                "${hours}h ${minutes}m"
                            }
                        }

                        val background = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }

                        val foreground = when {
                            isSelected ->
                                MaterialTheme.colorScheme.onPrimaryContainer
                            isFuture ->
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.4f
                                )
                            else ->
                                MaterialTheme.colorScheme.onSurface
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(background)
                                .clickable(
                                    enabled = !isFuture,
                                    role = Role.Button
                                ) {
                                    onDateSelected(date)
                                }
                                .semantics {
                                    selected = isSelected
                                    contentDescription = if (isFuture) {
                                        "$date, future date"
                                    } else {
                                        "$date, ${totalMs / 1_000L} seconds recorded"
                                    }
                                }
                                .heightIn(min = 64.dp)
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = dayNumber.toString(),
                                color = foreground
                            )

                            Text(
                                text = usageLabel,
                                color = foreground,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}