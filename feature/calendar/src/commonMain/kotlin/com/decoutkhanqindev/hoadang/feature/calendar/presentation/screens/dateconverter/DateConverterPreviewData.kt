package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertDirectionValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.LunarInputUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.toConvertResultUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterState
import kotlinx.datetime.LocalDate

internal object DateConverterPreviewData {
    private val years = (1900..2100).map { it.toString() }

    fun solar(): DateConverterState = DateConverterState(
        direction = ConvertDirectionValue.SOLAR_TO_LUNAR,
        solarInput = LocalDate(2026, 12, 16),
        lunarYearLabels = years,
        result = LunarCalendar.dayOf(LocalDate(2026, 12, 16)).toConvertResultUiModel(),
    )

    fun lunar(): DateConverterState = DateConverterState(
        direction = ConvertDirectionValue.LUNAR_TO_SOLAR,
        lunarInput = LunarInputUiModel(day = 15, month = 1, year = 2027, yearCanChi = "Đinh Mùi"),
        lunarYearLabels = years,
        result = LunarCalendar.dayOf(LocalDate(2027, 2, 20)).toConvertResultUiModel(),
    )

    fun error(): DateConverterState = DateConverterState(
        direction = ConvertDirectionValue.LUNAR_TO_SOLAR,
        lunarInput = LunarInputUiModel(day = 30, month = 12, year = 2026, yearCanChi = "Bính Ngọ"),
        lunarYearLabels = years,
        error = ConvertErrorUiModel.DateNotExisting(
            monthName = "tháng Chạp",
            yearCanChi = "Bính Ngọ",
            monthLength = 29,
            isLastMonthOfYear = true,
            lastDaySolar = LocalDate(2027, 2, 5),
            lastDayWeekdayName = "Thứ Sáu",
        ),
    )
}
