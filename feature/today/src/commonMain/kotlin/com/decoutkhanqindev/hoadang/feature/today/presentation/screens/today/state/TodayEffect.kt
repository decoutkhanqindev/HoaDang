package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state

sealed interface TodayEffect {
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
