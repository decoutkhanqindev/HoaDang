package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state

sealed interface SettingsIntent {
    data class ToggleAnalytics(val isEnabled: Boolean) : SettingsIntent
    data object NavigateToDisplaySettings : SettingsIntent
    data object NavigateToNotificationSettings : SettingsIntent
    data object NavigateToWidgetSettings : SettingsIntent
    data object NavigateToDevoteeInfo : SettingsIntent
    data object NavigateToBackup : SettingsIntent
    data object NavigateToContentInfo : SettingsIntent
    data object NavigateToAbout : SettingsIntent
    data object NavigateBack : SettingsIntent
    data object SettingsShown : SettingsIntent
}
