package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state

sealed interface DayDetailIntent {
    data object NavigateBack : DayDetailIntent

    data object OpenPrayer : DayDetailIntent

    data object NavigateToEventForm : DayDetailIntent

    data object ReloadDay : DayDetailIntent

    data object ShowShareDay : DayDetailIntent

    data object DismissShareDay : DayDetailIntent

    data object ShareImage : DayDetailIntent

    data object SaveImage : DayDetailIntent

    data class ShareImageResult(val isSuccess: Boolean) : DayDetailIntent

    data class SaveImageResult(val isSuccess: Boolean) : DayDetailIntent
}
