package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidayGroupUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidayRowUiModel
import kotlinx.datetime.LocalDate

data class HolidaysState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val updatedAt: LocalDate? = null,
    val yearsWithoutDayOffData: List<Int> = emptyList(),
    val groups: List<HolidayGroupUiModel> = emptyList(),
    val pastRows: List<HolidayRowUiModel> = emptyList(),
    val isPastExpanded: Boolean = false,
    val currentYear: Int = 0,
)
