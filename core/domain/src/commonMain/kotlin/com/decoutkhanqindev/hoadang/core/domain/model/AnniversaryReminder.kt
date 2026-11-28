package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalTime

data class AnniversaryReminder(
    val daysBefore: Int = 7,
    val time: LocalTime = LocalTime(9, 0),
    val isEveningBeforeEnabled: Boolean = true,
    val eveningTime: LocalTime = LocalTime(18, 0),
)
