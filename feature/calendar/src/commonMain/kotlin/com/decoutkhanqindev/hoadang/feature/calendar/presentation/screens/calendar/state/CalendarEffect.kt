package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state

sealed interface CalendarEffect {
    sealed interface Open : CalendarEffect {
        data class NavigateToDayDetail(val dateIso: String) : Open

        data class NavigateToMemorial(val deceasedId: Long) : Open

        data class NavigateToEventForm(val eventId: Long) : Open

        data class NavigateToFestival(val occasionId: String) : Open

        data object NavigateToHolidays : Open

        data object NavigateToDateConverter : Open

        data object NavigateToMemorials : Open
    }
}
