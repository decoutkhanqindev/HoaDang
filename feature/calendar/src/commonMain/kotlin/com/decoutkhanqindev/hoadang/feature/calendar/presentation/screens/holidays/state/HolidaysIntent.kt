package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state

sealed interface HolidaysIntent {
    data class TogglePastHolidays(val isExpanded: Boolean) : HolidaysIntent

    data class NavigateToFestival(val occasionId: String) : HolidaysIntent

    data object NavigateBack : HolidaysIntent

    data object Retry : HolidaysIntent
}
