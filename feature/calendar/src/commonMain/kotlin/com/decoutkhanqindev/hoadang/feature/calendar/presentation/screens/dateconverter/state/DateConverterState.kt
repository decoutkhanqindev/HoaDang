package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertDirectionValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertResultUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.LunarInputUiModel
import kotlinx.datetime.LocalDate

data class DateConverterState(
    val direction: ConvertDirectionValue = ConvertDirectionValue.SOLAR_TO_LUNAR,
    val solarInput: LocalDate? = null,
    val lunarInput: LunarInputUiModel = LunarInputUiModel(),
    val lunarYearLabels: List<String> = emptyList(),
    val result: ConvertResultUiModel? = null,
    val error: ConvertErrorUiModel? = null,
) {
    val canCreate: Boolean get() = result != null && error == null
}
