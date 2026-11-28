package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class MindfulnessSettings(
    val isEnabled: Boolean,
    val intervalMinutes: Int,
    val windowStart: LocalTime,
    val windowEnd: LocalTime,
    val days: Set<DayOfWeek>,
    val bellId: String,
    val skipUntil: LocalDate?,
)
