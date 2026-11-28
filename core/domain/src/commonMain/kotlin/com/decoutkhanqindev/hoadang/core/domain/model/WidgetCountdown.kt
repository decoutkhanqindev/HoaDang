package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class WidgetCountdown(val title: String, val date: LocalDate, val daysLeft: Int, val target: NotificationTarget)
