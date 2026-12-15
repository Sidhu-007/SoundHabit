package com.example.eartracker.stats

import com.example.eartracker.data.entity.ListeningSession
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class UsageSummary(
    val totalMs: Long,
    val dayCount: Long
) {
    val averageMs: Long
        get() = if (dayCount > 0L) {
            totalMs / dayCount
        } else {
            0L
        }
}

object UsageCalculator {

    fun totalForDay(
        sessions: List<ListeningSession>,
        date: LocalDate,
        zone: ZoneId
    ): Long {
        val dayStart = date
            .atStartOfDay(zone)
            .toInstant()

        val dayEnd = date
            .plusDays(1)
            .atStartOfDay(zone)
            .toInstant()

        return sessions.sumOf { session ->
            val sessionStart =
                Instant.ofEpochMilli(session.startedAtEpochMs)

            val sessionEnd = sessionStart.plusMillis(
                session.durationMs.coerceAtLeast(0L)
            )

            val overlapStart = maxOf(sessionStart, dayStart)
            val overlapEnd = minOf(sessionEnd, dayEnd)

            if (overlapEnd > overlapStart) {
                Duration.between(
                    overlapStart,
                    overlapEnd
                ).toMillis()
            } else {
                0L
            }
        }
    }

    fun summaryForRange(
        sessions: List<ListeningSession>,
        startDate: LocalDate,
        endDateInclusive: LocalDate,
        today: LocalDate,
        zone: ZoneId
    ): UsageSummary {
        require(endDateInclusive >= startDate) {
            "The end date must not precede the start date."
        }

        val includedEnd = minOf(endDateInclusive, today)

        if (includedEnd < startDate) {
            return UsageSummary(
                totalMs = 0L,
                dayCount = 0L
            )
        }

        val dayCount =
            ChronoUnit.DAYS.between(startDate, includedEnd) + 1L

        val totalMs = (0L until dayCount).sumOf { offset ->
            totalForDay(
                sessions = sessions,
                date = startDate.plusDays(offset),
                zone = zone
            )
        }

        return UsageSummary(
            totalMs = totalMs,
            dayCount = dayCount
        )
    }
}