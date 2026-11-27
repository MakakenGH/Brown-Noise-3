package com.deepbrown.noise

/** User-facing copy and timer formatting, kept pure so it can be unit-tested. */

fun formatSoundCount(count: Int): String =
    if (count == 1) "1 sound" else "$count sounds"

fun formatTimerReadout(remainingMs: Long): String? {
    if (remainingMs <= 0L) return null
    val totalSeconds = (remainingMs + 999) / 1000
    return if (totalSeconds >= 120) {
        "${(totalSeconds + 59) / 60} min left"
    } else {
        "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')} left"
    }
}

fun timerProgress(remainingMs: Long, totalMs: Long): Float {
    if (totalMs <= 0L) return 0f
    return (remainingMs.toFloat() / totalMs).coerceIn(0f, 1f)
}

fun playerReadout(
    remainingMs: Long,
    statusText: String?,
    timerFinished: Boolean = false,
    starting: Boolean = false,
): String? = when {
    starting -> "Starting…"
    timerFinished -> "Timer finished"
    else -> formatTimerReadout(remainingMs) ?: statusText
}

fun noiseSubtitle(colorLabel: String): String = "$colorLabel noise"
