package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state

sealed interface ExactAlarmIntent {
    data object OpenExactAlarmSettings : ExactAlarmIntent

    data object NavigateBack : ExactAlarmIntent
}
