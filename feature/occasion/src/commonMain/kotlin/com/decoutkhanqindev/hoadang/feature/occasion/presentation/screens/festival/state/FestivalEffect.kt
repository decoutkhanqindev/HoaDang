package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state

import org.jetbrains.compose.resources.StringResource

sealed interface FestivalEffect {
    data class NavigateToPrayer(val prayerId: String, val dateIso: String) : FestivalEffect

    data class ShareFestival(
        val name: String,
        val weekdayName: String,
        val lunarDateText: String,
        val items: List<String>,
    ) : FestivalEffect

    data object NavigateBack : FestivalEffect

    data object RequestNotificationPermission : FestivalEffect

    data object OpenNotificationSettings : FestivalEffect

    data class ShowMessage(val message: StringResource, val actionLabel: StringResource? = null) : FestivalEffect
}
