package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state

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
    val upcoming: TodayUpcomingState = TodayUpcomingState(),
)

data class TodayDayState(
    val today: LocalDate? = null,
    val selectedDate: LocalDate? = null,
    val leaf: DayLeafUiModel? = null,
    val dayItems: List<UpcomingUiModel> = emptyList(),
) {
    val isOtherDay: Boolean get() = selectedDate != null && selectedDate != today
}

data class TodayUpcomingState(
    val items: List<UpcomingUiModel> = emptyList(),
)
