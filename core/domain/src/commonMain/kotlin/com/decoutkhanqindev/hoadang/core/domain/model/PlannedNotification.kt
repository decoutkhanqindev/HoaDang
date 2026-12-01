package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

data class PlannedNotification(
    val id: String,
    val at: LocalDateTime,
    val kind: NotificationKind,
    val date: LocalDate,
    val lunar: LunarDate,
    val name: String?,
    val daysBefore: Int,
    val target: NotificationTarget,
    val isExact: Boolean = false,
)
