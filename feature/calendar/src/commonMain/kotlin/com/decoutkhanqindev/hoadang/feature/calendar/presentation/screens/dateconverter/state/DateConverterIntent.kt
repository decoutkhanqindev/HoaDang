package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertDirectionValue

sealed interface DateConverterIntent {
    data class SelectDirection(val direction: ConvertDirectionValue) : DateConverterIntent

    data class ChangeSolarDate(val day: Int, val month: Int, val year: Int) : DateConverterIntent

    data class ChangeLunarDate(val day: Int, val month: Int, val year: Int) : DateConverterIntent

    data class ToggleLeapMonth(val isEnabled: Boolean) : DateConverterIntent

    data object SelectLastDayOfMonth : DateConverterIntent

    data object NavigateToDeceasedForm : DateConverterIntent

    data object NavigateToEventForm : DateConverterIntent

    data object NavigateBack : DateConverterIntent
}
