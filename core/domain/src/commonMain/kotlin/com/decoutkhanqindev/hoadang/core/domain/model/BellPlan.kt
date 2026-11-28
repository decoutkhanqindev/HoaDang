package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDateTime

data class BellPlan(
    val nextAt: LocalDateTime?,
    val dailyMarks: List<BellMark>,
    val bellId: String,
    val isThinned: Boolean,
)
