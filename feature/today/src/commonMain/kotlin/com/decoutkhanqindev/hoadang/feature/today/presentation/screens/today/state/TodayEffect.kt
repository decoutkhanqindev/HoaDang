package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state

import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.ShareKindValue
import org.jetbrains.compose.resources.StringResource

sealed interface TodayEffect {
    data class ShowMessage(val message: StringResource) : TodayEffect

    sealed interface Share : TodayEffect {
        data class ShareImage(val kind: ShareKindValue) : Share

        data class SaveImage(val kind: ShareKindValue) : Share
    }

    sealed interface Reminder : TodayEffect {
        data object RequestNotificationPermission : Reminder

        data object OpenNotificationSettings : Reminder
    }

    sealed interface Day : TodayEffect {
        data class NavigateToDayDetail(val dateIso: String) : Day
    }

    sealed interface Upcoming : TodayEffect {
        data class NavigateToPrayer(val prayerId: String, val dateIso: String) : Upcoming

        data class NavigateToFestival(val occasionId: String) : Upcoming

        data class NavigateToMemorial(val deceasedId: Long) : Upcoming

        data class NavigateToEventForm(val eventId: Long?, val dateIso: String?) : Upcoming

        data object NavigateToInstrument : Upcoming

        data object NavigateToSutras : Upcoming

        data object NavigateToMeditationSetup : Upcoming

        data object NavigateToSettings : Upcoming
    }
}
