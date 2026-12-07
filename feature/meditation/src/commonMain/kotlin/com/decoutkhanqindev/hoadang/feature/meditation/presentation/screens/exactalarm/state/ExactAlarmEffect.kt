package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state

import org.jetbrains.compose.resources.StringResource

sealed interface ExactAlarmEffect {
    data object OpenExactAlarmSettings : ExactAlarmEffect

    data class ShowMessage(val message: StringResource) : ExactAlarmEffect

    data object NavigateBack : ExactAlarmEffect
}
