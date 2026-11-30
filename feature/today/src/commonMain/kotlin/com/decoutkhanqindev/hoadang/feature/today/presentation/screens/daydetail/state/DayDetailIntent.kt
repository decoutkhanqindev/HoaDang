package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state

sealed interface DayDetailIntent {
    data object NavigateBack : DayDetailIntent

    data object OpenPrayer : DayDetailIntent

    data object NavigateToEventForm : DayDetailIntent

    data object ReloadDay : DayDetailIntent
}
