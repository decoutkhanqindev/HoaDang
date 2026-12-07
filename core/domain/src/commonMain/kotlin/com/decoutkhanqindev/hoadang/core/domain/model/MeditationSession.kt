package com.decoutkhanqindev.hoadang.core.domain.model

import kotlin.time.Instant

data class MeditationSession(
    val startedAt: Instant,
    val plannedSeconds: Int,
    val pausedAt: Instant?,
    val pausedTotalSeconds: Int,
)
