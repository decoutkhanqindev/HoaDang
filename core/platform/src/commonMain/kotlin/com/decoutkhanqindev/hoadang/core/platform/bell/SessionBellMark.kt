package com.decoutkhanqindev.hoadang.core.platform.bell

import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

data class SessionBellMark(val at: Instant, val isEnd: Boolean)

fun sessionBellMarks(now: Instant, endAt: Instant, durationMinutes: Int, intervalMinutes: Int?): List<SessionBellMark> {
    val startAt = endAt - durationMinutes.minutes
    val intervalMarks = if (intervalMinutes == null || intervalMinutes <= 0) {
        emptyList()
    } else {
        generateSequence(startAt + intervalMinutes.minutes) { it + intervalMinutes.minutes }
            .takeWhile { it < endAt }
            .filter { it > now }
            .map { SessionBellMark(it, isEnd = false) }
            .toList()
    }
    return if (endAt > now) intervalMarks + SessionBellMark(endAt, isEnd = true) else intervalMarks
}
