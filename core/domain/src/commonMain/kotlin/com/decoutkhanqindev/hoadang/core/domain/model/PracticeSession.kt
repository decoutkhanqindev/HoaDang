package com.decoutkhanqindev.hoadang.core.domain.model

import kotlin.time.Instant

data class PracticeSession(
    val id: Long,
    val type: PracticeType,
    val startedAt: Instant,
    val durationSeconds: Int,
    val count: Int,
)
