package com.example.eartracker.monitoring

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConnectionSessionTimer(
    private val nowMs: () -> Long = { SystemClock.elapsedRealtime() }
) {
    private var startedAtMs: Long? = null

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    fun start() {
        if (startedAtMs != null) return

        startedAtMs = nowMs()
        _elapsedMs.value = 0L
    }

    fun refresh() {
        val start = startedAtMs ?: return
        _elapsedMs.value = (nowMs() - start).coerceAtLeast(0L)
    }

    fun stop() {
        refresh()
        startedAtMs = null
    }
}