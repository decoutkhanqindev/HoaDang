package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state

sealed interface SettingsEffect {
    data object NavigateToDisplaySettings : SettingsEffect
    data object NavigateToNotificationSettings : SettingsEffect
    data object NavigateToWidgetSettings : SettingsEffect
    data object NavigateToDevoteeInfo : SettingsEffect
    data object NavigateToBackup : SettingsEffect
    data object NavigateToContentInfo : SettingsEffect
    data object NavigateToAbout : SettingsEffect
    data object NavigateBack : SettingsEffect
}
