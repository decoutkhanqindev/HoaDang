package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalTime

data class ReminderSettings(
    val isMoonDaysEnabled: Boolean,
    val moonDayTime: LocalTime,
    val isMoonDayMorningEnabled: Boolean,
    val isOccasionsEnabled: Boolean,
    val occasionEnabled: Map<String, Boolean>,
    val occasionDaysBefore: List<Int>,
    val occasionTime: LocalTime,
    val isAnniversariesEnabled: Boolean,
)
