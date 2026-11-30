package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state

import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.QuoteUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingUiModel
import kotlinx.datetime.LocalDate

data class TodayState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val quote: QuoteUiModel? = null,
    val isPracticeFirst: Boolean = false,
    val day: TodayDayState = TodayDayState(),
    val picker: TodayPickerState = TodayPickerState(),
    val upcoming: TodayUpcomingState = TodayUpcomingState(),
    val reminder: TodayReminderState = TodayReminderState(),
    val share: TodayShareState = TodayShareState(),
)

data class TodayDayState(
    val today: LocalDate? = null,
    val selectedDate: LocalDate? = null,
    val leaf: DayLeafUiModel? = null,
    val dayItems: List<UpcomingUiModel> = emptyList(),
    val isLeafFading: Boolean = false,
) {
    val isOtherDay: Boolean get() = selectedDate != null && selectedDate != today
}

data class TodayPickerState(
    val showDatePicker: Boolean = false,
    val picker: DatePickerUiModel = DatePickerUiModel(),
)

data class TodayUpcomingState(
    val items: List<UpcomingUiModel> = emptyList(),
)

data class TodayReminderState(
    val showReminderCard: Boolean = false,
)

data class TodayShareState(
    val showShareDay: Boolean = false,
    val showShareQuote: Boolean = false,
    val isPreparingImage: Boolean = false,
)
