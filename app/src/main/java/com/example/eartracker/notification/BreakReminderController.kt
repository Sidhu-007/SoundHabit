package com.example.eartracker.monitoring

import android.os.SystemClock
import com.example.eartracker.model.ConnectionStatus
import com.example.eartracker.model.HeadphoneState
import com.example.eartracker.notification.BreakReminderNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class BreakReminderController(
    private val scope: CoroutineScope,
    private val notification: BreakReminderNotification,
    private val intervalMinutes: Long = 60L
) {
    private var observationJob: Job? = null

    init {
        require(intervalMinutes in 1L..1_440L)
    }

    fun start(states: StateFlow<HeadphoneState>) {
        if (observationJob != null) {
            return
        }

        observationJob = scope.launch {
            states
                .map { state ->
                    state.connectionStatus == ConnectionStatus.CONNECTED
                }
                .distinctUntilChanged()
                .collectLatest { connected ->
                    notification.cancel()

                    if (!connected) {
                        return@collectLatest
                    }

                    val startedAtMs = SystemClock.elapsedRealtime()

                    delay(intervalMinutes * 60_000L)

                    if (
                        states.value.connectionStatus ==
                        ConnectionStatus.CONNECTED
                    ) {
                        val elapsedMinutes =
                            (SystemClock.elapsedRealtime() - startedAtMs) /
                                    60_000L

                        notification.show(elapsedMinutes)
                    }
                }
        }
    }

    fun stop() {
        observationJob?.cancel()
        observationJob = null
        notification.cancel()
    }
}