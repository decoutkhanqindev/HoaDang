package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDateWithWeekday
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFull
import com.decoutkhanqindev.hoadang.core.domain.model.LunarConversion
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_day
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_error_leap
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_error_length
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_leap_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_leap_none
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_month_label
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_year_label
import com.decoutkhanqindev.hoadang.feature.calendar.resources.date_picker_error_after_today
import com.decoutkhanqindev.hoadang.feature.calendar.resources.date_picker_lunar_result
import com.decoutkhanqindev.hoadang.feature.calendar.resources.date_picker_solar_result
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

enum class DatePickerModeValue { LUNAR, SOLAR }

data class DatePickerUiModel(
    val isVisible: Boolean = false,
    val mode: DatePickerModeValue = DatePickerModeValue.LUNAR,
    val day: Int = 1,
    val month: Int = 1,
    val year: Int = 2000,
    val hasYear: Boolean = true,
    val firstYear: Int = 1900,
    val lastYear: Int = 2100,
    val isLeapMonth: Boolean = false,
    val yearLeapMonth: Int? = null,
    val yearCanChi: String = "",
    val yearLabels: List<String> = emptyList(),
    val lunarResult: LunarDate? = null,
    val solarResult: LocalDate? = null,
    val resultText: String = "",
    val error: DatePickerErrorUiModel? = null,
) {
    val canToggleLeapMonth: Boolean get() = mode == DatePickerModeValue.LUNAR && yearLeapMonth == month
}

sealed interface DatePickerErrorUiModel {
    data class DateNotExisting(val monthName: String, val yearCanChi: String, val monthLength: Int) : DatePickerErrorUiModel

    data class LeapMonthNotInYear(val month: Int, val yearCanChi: String) : DatePickerErrorUiModel

    data object AfterToday : DatePickerErrorUiModel
}

fun datePickerOf(
    mode: DatePickerModeValue,
    day: Int,
    month: Int,
    year: Int,
    isLeapMonth: Boolean,
    firstYear: Int,
    lastYear: Int,
    hasYear: Boolean = true,
): DatePickerUiModel = DatePickerUiModel(
    isVisible = true,
    mode = mode,
    hasYear = hasYear,
    firstYear = firstYear,
    lastYear = lastYear,
    yearLabels = (firstYear..lastYear).map { y ->
        if (mode == DatePickerModeValue.LUNAR) "${canChiName(LunarCalendar.yearCanChi(y))} $y" else y.toString()
    },
).withDate(day, month, year.coerceIn(firstYear, lastYear), isLeapMonth)

fun DatePickerUiModel.withDate(day: Int, month: Int, year: Int, isLeapMonth: Boolean): DatePickerUiModel {
    val leapMonth = if (mode == DatePickerModeValue.LUNAR) LunarCalendar.leapMonthOf(year) else null
    return copy(
        day = day,
        month = month,
        year = year,
        isLeapMonth = isLeapMonth && leapMonth == month,
        yearLeapMonth = leapMonth,
        yearCanChi = canChiName(LunarCalendar.yearCanChi(year)),
    )
}

suspend fun DatePickerUiModel.resolve(
    convertLunarToSolarUseCase: ConvertLunarToSolarUseCase,
    convertSolarToLunarUseCase: ConvertSolarToLunarUseCase,
): Result<DatePickerUiModel> = when (mode) {
    DatePickerModeValue.LUNAR -> convertLunarToSolarUseCase(LunarDate(day, month, year, isLeapMonth)).map { conversion ->
        when (conversion) {
            is LunarConversion.Found -> copy(
                lunarResult = conversion.day.lunar,
                solarResult = conversion.day.date,
                resultText = solarDateWithWeekday(conversion.day.date),
                error = null,
            )
            is LunarConversion.DateNotExisting -> copy(
                lunarResult = null,
                solarResult = null,
                resultText = "",
                error = DatePickerErrorUiModel.DateNotExisting(lunarMonthName(month, isLeapMonth), yearCanChi, conversion.monthLength),
            )
            is LunarConversion.LeapMonthNotInYear -> copy(
                lunarResult = null,
                solarResult = null,
                resultText = "",
                error = DatePickerErrorUiModel.LeapMonthNotInYear(month, yearCanChi),
            )
        }
    }
    DatePickerModeValue.SOLAR -> {
        val first = LocalDate(year, month, 1)
        val lastDay = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).day
        val date = LocalDate(year, month, day.coerceIn(1, lastDay))
        convertSolarToLunarUseCase(date).map { found ->
            copy(
                day = date.day,
                lunarResult = found.lunar,
                solarResult = date,
                resultText = lunarFull(found.lunar, found.yearCanChi),
                error = null,
            )
        }
    }
}

@Composable
fun DatePickerUiModel.columns(): List<AppWheelColumn> {
    val isLunar = mode == DatePickerModeValue.LUNAR
    val columns = listOf(
        AppWheelColumn(
            items = (1..(if (isLunar) 30 else 31)).map { it.toString() },
            selectedIndex = day - 1,
            label = stringResource(Res.string.calendar_converter_day),
            width = if (isLunar) 56.dp else 60.dp,
            isInvalid = error is DatePickerErrorUiModel.DateNotExisting,
        ),
        AppWheelColumn(
            items = (1..12).map { if (isLunar) lunarMonthName(it, false) else stringResource(Res.string.calendar_picker_month, it) },
            selectedIndex = month - 1,
            label = stringResource(Res.string.calendar_picker_month_label),
            width = if (isLunar) 110.dp else 112.dp,
        ),
        AppWheelColumn(
            items = yearLabels,
            selectedIndex = year - firstYear,
            label = stringResource(Res.string.calendar_picker_year_label),
            width = if (isLunar) 132.dp else 84.dp,
        ),
    )
    return if (hasYear) columns else columns.take(2)
}

fun DatePickerUiModel.dateOf(columnIndex: Int, itemIndex: Int): Triple<Int, Int, Int> = Triple(
    if (columnIndex == 0) itemIndex + 1 else day,
    if (columnIndex == 1) itemIndex + 1 else month,
    if (columnIndex == 2 && hasYear) itemIndex + firstYear else year,
)

@Composable
fun DatePickerUiModel.errorText(): String? = when (val e = error) {
    is DatePickerErrorUiModel.DateNotExisting ->
        stringResource(Res.string.calendar_converter_error_length, e.monthName.replaceFirstChar { it.uppercase() }, e.yearCanChi, e.monthLength)
    is DatePickerErrorUiModel.LeapMonthNotInYear -> stringResource(Res.string.calendar_converter_error_leap, e.yearCanChi, e.month)
    DatePickerErrorUiModel.AfterToday -> stringResource(Res.string.date_picker_error_after_today)
    null -> null
}

@Composable
fun DatePickerUiModel.resultLine(): String = when {
    resultText.isEmpty() -> ""
    mode == DatePickerModeValue.LUNAR -> stringResource(Res.string.date_picker_solar_result, resultText)
    else -> stringResource(Res.string.date_picker_lunar_result, resultText)
}

@Composable
fun DatePickerUiModel.leapNote(): String =
    yearLeapMonth?.let { stringResource(Res.string.calendar_converter_leap_month, yearCanChi, it) }
        ?: stringResource(Res.string.calendar_converter_leap_none, yearCanChi)
