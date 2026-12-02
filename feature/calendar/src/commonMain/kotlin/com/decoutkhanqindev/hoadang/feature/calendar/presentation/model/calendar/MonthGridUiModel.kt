package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import kotlinx.datetime.LocalDate

data class MonthGridUiModel(
    val year: Int,
    val month: Int,
    val weeks: Int,
    val cells: List<DayCellUiModel>,
    val lunarMonths: List<LunarMonthUiModel>,
    val canGoPrevious: Boolean,
    val canGoNext: Boolean,
) {
    val selectedIndex: Int get() = cells.indexOfFirst { it.isSelected }

    fun withSelected(date: LocalDate?): MonthGridUiModel = copy(cells = cells.map { it.copy(isSelected = it.date == date) })

    companion object {
        const val FIRST_YEAR = 1900
        const val LAST_YEAR = 2100
    }
}

fun MonthGrid.toMonthGridUiModel(selectedDate: LocalDate?): MonthGridUiModel = MonthGridUiModel(
    year = year,
    month = month,
    weeks = weeks,
    cells = cells.map { it.toDayCellUiModel(selectedDate) },
    lunarMonths = lunarMonths.map { it.toLunarMonthUiModel() },
    canGoPrevious = year * 12 + month > MonthGridUiModel.FIRST_YEAR * 12 + 1,
    canGoNext = year * 12 + month < MonthGridUiModel.LAST_YEAR * 12 + 12,
)
