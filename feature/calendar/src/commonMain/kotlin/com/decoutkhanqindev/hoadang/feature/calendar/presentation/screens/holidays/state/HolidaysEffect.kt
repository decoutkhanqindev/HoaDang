package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state

sealed interface HolidaysEffect {
    data class NavigateToFestival(val occasionId: String) : HolidaysEffect

    data object NavigateBack : HolidaysEffect
}
