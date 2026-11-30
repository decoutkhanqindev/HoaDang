package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state

import org.jetbrains.compose.resources.StringResource

sealed interface DayDetailEffect {
    data object NavigateBack : DayDetailEffect

    data class NavigateToPrayer(val prayerId: String, val dateIso: String) : DayDetailEffect

    data class NavigateToEventForm(val dateIso: String) : DayDetailEffect

    data object ShareImage : DayDetailEffect

    data object SaveImage : DayDetailEffect

    data class ShowMessage(val message: StringResource) : DayDetailEffect
}
