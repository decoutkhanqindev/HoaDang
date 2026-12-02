package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state

sealed interface DateConverterEffect {
    data class NavigateToDeceasedForm(
        val lunarDay: Int,
        val lunarMonth: Int,
        val lunarYear: Int,
        val isLeapMonth: Boolean,
    ) : DateConverterEffect

    data class NavigateToEventForm(val dateIso: String) : DateConverterEffect

    data object NavigateBack : DateConverterEffect

    data object RejectDate : DateConverterEffect
}
