package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalTime

data class EventReminder(val daysBefore: Int = 1, val time: LocalTime = LocalTime(9, 0))
