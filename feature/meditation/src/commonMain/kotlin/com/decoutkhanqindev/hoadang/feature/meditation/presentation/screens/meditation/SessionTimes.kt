package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

data class SessionTimes(val remainingSeconds: Int, val elapsedSeconds: Int)

fun MeditationSession.timesAt(now: Instant): SessionTimes {
    val until = pausedAt ?: now
    val elapsed = ((until - startedAt).inWholeSeconds - pausedTotalSeconds).toInt().coerceIn(0, plannedSeconds)
    return SessionTimes(remainingSeconds = plannedSeconds - elapsed, elapsedSeconds = elapsed)
}

fun MeditationSession.endAt(): Instant = startedAt + (plannedSeconds + pausedTotalSeconds).seconds

fun hasCrossedIntervalMark(fromSeconds: Int, toSeconds: Int, intervalSeconds: Int, plannedSeconds: Int): Boolean {
    if (intervalSeconds <= 0 || toSeconds <= fromSeconds) return false
    val mark = toSeconds / intervalSeconds * intervalSeconds
    return mark > fromSeconds && mark in 1 until plannedSeconds
}
