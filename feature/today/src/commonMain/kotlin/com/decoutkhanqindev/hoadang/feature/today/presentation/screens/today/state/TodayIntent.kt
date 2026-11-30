package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state

import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingUiModel
import kotlinx.datetime.LocalDate

sealed interface TodayIntent {
    sealed interface Day : TodayIntent {
        data object SelectPreviousDay : Day

        data object SelectNextDay : Day

        data object SelectToday : Day

        data object TickClock : Day

        data object ReloadDay : Day

        data object NavigateToDayDetail : Day
    }

    sealed interface Picker : TodayIntent {
        data object ShowDatePicker : Picker

        data object DismissDatePicker : Picker

        data class ChangePickerMode(val isLunar: Boolean) : Picker

        data class ChangePickerMonth(val offset: Int) : Picker

        data class SelectPickerDate(val date: LocalDate) : Picker

        data object SelectPickerToday : Picker

        data object ConfirmPickerDate : Picker
    }

    sealed interface Upcoming : TodayIntent {
        data class OpenUpcomingItem(val item: UpcomingUiModel) : Upcoming

        data object NavigateToInstrument : Upcoming

        data object NavigateToSutras : Upcoming

        data object NavigateToMeditationSetup : Upcoming

        data object NavigateToSettings : Upcoming

        data object NavigateToEventForm : Upcoming
    }
}
