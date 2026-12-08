package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state

import org.jetbrains.compose.resources.StringResource

sealed interface NotificationSettingsEffect {
    data object RequestNotificationPermission : NotificationSettingsEffect

    data object OpenNotificationSettings : NotificationSettingsEffect

    data class ShowMessage(val message: StringResource, val actionLabel: StringResource? = null) : NotificationSettingsEffect

    data object NavigateToFestivalReminders : NotificationSettingsEffect

    data object NavigateToMindfulnessBell : NotificationSettingsEffect

    data object NavigateBack : NotificationSettingsEffect
}
