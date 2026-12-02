package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state

import kotlinx.datetime.LocalDate

sealed interface CalendarIntent {
    sealed interface Month : CalendarIntent {
        data class SelectDay(val date: LocalDate) : Month

        data object ShowPreviousMonth : Month

        data object ShowNextMonth : Month

        data object SelectToday : Month

        data object TickClock : Month
    }

    sealed interface Picker : CalendarIntent {
        data object ShowMonthYearPicker : Picker

        data object DismissMonthYearPicker : Picker

        data class ChangePickerMonth(val month: Int) : Picker

        data class ChangePickerYear(val year: Int) : Picker

        data object SelectCurrentMonth : Picker

        data object ConfirmMonthYear : Picker
    }

    sealed interface Open : CalendarIntent {
        data object NavigateToDayDetail : Open

        data class NavigateToMemorial(val deceasedId: Long) : Open

        data class NavigateToEventForm(val eventId: Long) : Open

        data class NavigateToFestival(val occasionId: String) : Open

        data object NavigateToHolidays : Open

        data object NavigateToDateConverter : Open

        data object NavigateToMemorials : Open
    }

    data object Retry : CalendarIntent
}
