package com.example.eartracker.ui.dashboard

import android.util.Log
import com.example.eartracker.data.entity.ListeningSession
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eartracker.data.repository.ListeningSessionRepository
import com.example.eartracker.monitoring.MonitoringSession
import com.example.eartracker.stats.UsageCalculator
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.example.eartracker.monitoring.MediaVolumeReader
import kotlinx.coroutines.flow.asStateFlow

data class TodayUsageState(
    val date: LocalDate? = null,
    val totalMs: Long? = null,
    val error: String? = null,
    val chartSessions: List<ListeningSession> = emptyList(),
    val zone: ZoneId = ZoneId.systemDefault()
)

class DashboardViewModel(
    repository: ListeningSessionRepository,
    private val volumeReader: MediaVolumeReader
) : ViewModel() {
    private val _volumePercent =
        MutableStateFlow(volumeReader.readPercentage())

    val volumePercent = _volumePercent.asStateFlow()
    val state = MonitoringSession.state
    val elapsedMs = MonitoringSession.elapsedMs
    val running = MonitoringSession.running

    private val refreshRequests = MutableStateFlow(0L)

    val todayUsage = combine(
        repository.sessions,
        MonitoringSession.activeSession,
        refreshRequests
    ) { savedSessions, activeSession, _ ->
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val savedMs = UsageCalculator.totalForDay(
            sessions = savedSessions,
            date = today,
            zone = zone
        )

        val activeMs = UsageCalculator.totalForDay(
            sessions = listOfNotNull(activeSession),
            date = today,
            zone = zone
        )

        TodayUsageState(
            date = today,
            totalMs = savedMs + activeMs,
            chartSessions = savedSessions + listOfNotNull(activeSession),
            zone = zone
        )
    }
        .catch { error ->
            Log.e("EarTracker", "Today's total failed", error)

            emit(
                TodayUsageState(
                    error = "Could not load today's total."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0),
            initialValue = TodayUsageState()
        )

    fun refreshDuration() {
        MonitoringSession.refreshDuration()
        refreshRequests.value += 1L
        _volumePercent.value = volumeReader.readPercentage()
    }
}