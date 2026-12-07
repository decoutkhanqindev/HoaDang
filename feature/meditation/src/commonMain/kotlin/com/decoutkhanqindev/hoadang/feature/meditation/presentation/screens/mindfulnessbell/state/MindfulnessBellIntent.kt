package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state

import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.MindfulnessSheetValue
import kotlinx.datetime.DayOfWeek

sealed interface MindfulnessBellIntent {
    data class ToggleBell(val isEnabled: Boolean) : MindfulnessBellIntent

    data class NotificationPermissionResult(val isGranted: Boolean) : MindfulnessBellIntent

    data object OpenNotificationSettings : MindfulnessBellIntent

    data class SelectInterval(val minutes: Int) : MindfulnessBellIntent

    data class ToggleDay(val day: DayOfWeek) : MindfulnessBellIntent

    data class ShowSheet(val sheet: MindfulnessSheetValue) : MindfulnessBellIntent

    data object DismissSheet : MindfulnessBellIntent

    data class ChangeDraftTime(val minuteOfDay: Int) : MindfulnessBellIntent

    data object ConfirmTime : MindfulnessBellIntent

    data class SelectBell(val soundId: String) : MindfulnessBellIntent

    data class PreviewBell(val soundId: String) : MindfulnessBellIntent

    data object NavigateToExactAlarm : MindfulnessBellIntent

    data object NavigateBack : MindfulnessBellIntent
}
