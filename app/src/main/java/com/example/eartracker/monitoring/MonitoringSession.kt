package com.example.eartracker.monitoring

import com.example.eartracker.model.ConnectionStatus
import com.example.eartracker.data.entity.ListeningSession
import com.example.eartracker.model.HeadphoneState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object MonitoringSession {

    private val _activeSession =
        MutableStateFlow<ListeningSession?>(null)

    val activeSession = _activeSession.asStateFlow()
    private val timer = ConnectionSessionTimer()
    private var startedAtEpochMs: Long? = null
    private var startingHeadphones: HeadphoneState? = null

    private val _state = MutableStateFlow(HeadphoneState())
    val state = _state.asStateFlow()

    private val _running = MutableStateFlow(false)
    val running = _running.asStateFlow()

    val elapsedMs = timer.elapsedMs

    internal fun beginMonitoring() {
        _running.value = true
    }
    private fun publishActiveSession() {
        val start = startedAtEpochMs
        val headphones = startingHeadphones

        _activeSession.value = if (start != null && headphones != null) {
            ListeningSession(
                startedAtEpochMs = start,
                endedAtEpochMs = System.currentTimeMillis(),
                durationMs = timer.elapsedMs.value,
                deviceType = headphones.deviceType.name,
                deviceName = headphones.deviceName
            )
        } else {
            null
        }
    }

    internal fun updateHeadphones(
        newState: HeadphoneState
    ): ListeningSession? {
        val completed = when (newState.connectionStatus) {
            ConnectionStatus.CONNECTED -> {
                if (startedAtEpochMs == null) {
                    startedAtEpochMs = System.currentTimeMillis()
                    startingHeadphones = newState
                    timer.start()
                    publishActiveSession()
                }
                null
            }

            ConnectionStatus.DISCONNECTED -> completeSession()

            ConnectionStatus.NOT_CHECKED -> null
        }

        _state.value = newState
        return completed
    }

    fun refreshDuration() {
        timer.refresh()
        publishActiveSession()
    }
    private fun completeSession(): ListeningSession? {
        val start = startedAtEpochMs ?: return null
        val headphones = startingHeadphones ?: return null

        timer.stop()

        val completed = ListeningSession(
            startedAtEpochMs = start,
            endedAtEpochMs = System.currentTimeMillis(),
            durationMs = timer.elapsedMs.value,
            deviceType = headphones.deviceType.name,
            deviceName = headphones.deviceName
        )

        startedAtEpochMs = null
        startingHeadphones = null
        _activeSession.value = null


        return completed
    }
    internal fun finishMonitoring(): ListeningSession? {
        val completed = completeSession()

        _running.value = false
        _state.value = HeadphoneState()

        return completed
    }
}