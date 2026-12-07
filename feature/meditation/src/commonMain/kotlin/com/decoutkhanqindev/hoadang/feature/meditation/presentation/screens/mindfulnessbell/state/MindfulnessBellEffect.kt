package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state

import org.jetbrains.compose.resources.StringResource

sealed interface MindfulnessBellEffect {
    data object RequestNotificationPermission : MindfulnessBellEffect

    data object OpenNotificationSettings : MindfulnessBellEffect

    data class ShowMessage(val message: StringResource, val actionLabel: StringResource? = null) : MindfulnessBellEffect

    data object NavigateToExactAlarm : MindfulnessBellEffect

    data object NavigateBack : MindfulnessBellEffect
}
