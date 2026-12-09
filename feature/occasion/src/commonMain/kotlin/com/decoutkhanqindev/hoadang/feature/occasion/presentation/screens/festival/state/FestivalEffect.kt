package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state

import org.jetbrains.compose.resources.StringResource

sealed interface FestivalEffect {
    sealed interface Page : FestivalEffect {
        data class NavigateToPrayer(val prayerId: String, val dateIso: String) : Page

        data class ShareFestival(
            val name: String,
            val weekdayName: String,
            val lunarDateText: String,
            val items: List<String>,
        ) : Page

        data object NavigateBack : Page

        data class ShowMessage(val message: StringResource, val actionLabel: StringResource? = null) : Page
    }

    sealed interface Reminder : FestivalEffect {
        data object RequestNotificationPermission : Reminder

        data object OpenNotificationSettings : Reminder
    }
}
