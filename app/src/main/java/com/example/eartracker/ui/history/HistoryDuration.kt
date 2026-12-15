package com.example.eartracker.ui.history

fun formatHistoryDuration(milliseconds: Long): String {
    val safeMs = milliseconds.coerceAtLeast(0L)

    if (safeMs == 0L) return "0 min"
    if (safeMs < 60_000L) return "<1 min"

    val totalMinutes = safeMs / 60_000L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "$minutes min"
    }
}