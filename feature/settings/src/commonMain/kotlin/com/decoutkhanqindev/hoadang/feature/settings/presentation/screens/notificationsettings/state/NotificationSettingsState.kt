package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.notification.NotificationSheetValue
import kotlinx.datetime.LocalTime

data class NotificationSettingsState(
    val isNotificationOff: Boolean = false,
    val isMoonDaysEnabled: Boolean = true,
    val moonDayTime: LocalTime = LocalTime(18, 0),
    val isMoonDayMorningEnabled: Boolean = false,
    val isOccasionsEnabled: Boolean = true,
    val enabledOccasionCount: Int = 0,
    val occasionDaysBefore: List<Int> = emptyList(),
    val isAnniversariesEnabled: Boolean = true,
    val isBellEnabled: Boolean = false,
    val bellIntervalMinutes: Int = 30,
    val windowStart: LocalTime = LocalTime(7, 0),
    val windowEnd: LocalTime = LocalTime(21, 0),
    val sheet: NotificationSheetValue? = null,
    val draftStartMinuteOfDay: Int = 0,
    val draftEndMinuteOfDay: Int = 0,
)
