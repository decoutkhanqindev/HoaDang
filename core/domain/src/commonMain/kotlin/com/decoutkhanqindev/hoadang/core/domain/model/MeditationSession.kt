package com.decoutkhanqindev.hoadang.core.domain.model

import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

data class MeditationSession(
    val startedAt: Instant,
    val plannedSeconds: Int,
    val pausedAt: Instant?,
    val pausedTotalSeconds: Int,
) {
    fun endAt(): Instant = startedAt + (plannedSeconds + pausedTotalSeconds).seconds

    fun intervalMinutes(settings: MeditationSettings): Int? =
        settings.intervalMinutes.takeIf {
            settings.isIntervalEnabled && it > 0 && it * SECONDS_PER_MINUTE < plannedSeconds
        }

    private companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}
