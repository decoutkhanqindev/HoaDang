package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class WidgetSnapshot(
    val today: LocalDate,
    val days: List<WidgetDay>,
    val months: List<MonthGrid>,
    val countdown: WidgetCountdown?,
    val settings: WidgetSettings,
)
