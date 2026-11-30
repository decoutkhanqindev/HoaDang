package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state

sealed interface DayDetailEffect {
    data object NavigateBack : DayDetailEffect

    data class NavigateToPrayer(val prayerId: String, val dateIso: String) : DayDetailEffect

    data class NavigateToEventForm(val dateIso: String) : DayDetailEffect
}
