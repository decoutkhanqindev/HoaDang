package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.notification.NotificationSheetValue

sealed interface NotificationSettingsIntent {
    data class ToggleMoonDays(val isEnabled: Boolean) : NotificationSettingsIntent

    data class ToggleMoonDayMorning(val isEnabled: Boolean) : NotificationSettingsIntent

    data class ShowTimeSheet(val sheet: NotificationSheetValue) : NotificationSettingsIntent

    data object DismissTimeSheet : NotificationSettingsIntent

    data class ChangeDraftStartTime(val minuteOfDay: Int) : NotificationSettingsIntent

    data class ChangeDraftEndTime(val minuteOfDay: Int) : NotificationSettingsIntent

    data object ConfirmTimeSheet : NotificationSettingsIntent

    data class ToggleAnniversaries(val isEnabled: Boolean) : NotificationSettingsIntent

    data class ToggleMindfulness(val isEnabled: Boolean) : NotificationSettingsIntent

    data object EnableNotifications : NotificationSettingsIntent

    data class NotificationPermissionResult(val isGranted: Boolean) : NotificationSettingsIntent

    data object OpenNotificationSettings : NotificationSettingsIntent

    data object NavigateToFestivalReminders : NotificationSettingsIntent

    data object NavigateToMindfulnessBell : NotificationSettingsIntent

    data object NavigateBack : NotificationSettingsIntent
}
