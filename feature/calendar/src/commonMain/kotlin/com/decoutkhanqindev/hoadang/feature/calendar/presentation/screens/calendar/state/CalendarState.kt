package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.LunarMonthUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.UpcomingStubUiModel
import kotlinx.datetime.LocalDate

data class CalendarState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val month: CalendarMonthState = CalendarMonthState(),
    val picker: CalendarPickerState = CalendarPickerState(),
)

data class CalendarMonthState(
    val today: LocalDate? = null,
    val displayYear: Int = 0,
    val displayMonth: Int = 0,
    val selectedDate: LocalDate? = null,
    val grid: MonthGridUiModel? = null,
    val selectedDay: DayStubUiModel? = null,
    val dayItems: List<DayItemUiModel> = emptyList(),
    val nearestItem: UpcomingStubUiModel? = null,
)

data class CalendarPickerState(
    val showMonthYearPicker: Boolean = false,
    val month: Int = 1,
    val year: Int = MonthGridUiModel.FIRST_YEAR,
    val lunarMonths: List<LunarMonthUiModel> = emptyList(),
)
