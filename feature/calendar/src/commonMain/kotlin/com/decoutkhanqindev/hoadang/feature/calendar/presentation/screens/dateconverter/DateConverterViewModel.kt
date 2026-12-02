package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.model.LunarConversion
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertDirectionValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertResultUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.LunarInputUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.toConvertResultUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class DateConverterViewModel(
    direction: String,
    private val convertSolarToLunarUseCase: ConvertSolarToLunarUseCase,
    private val convertLunarToSolarUseCase: ConvertLunarToSolarUseCase,
    private val analytics: Analytics,
    clock: Clock,
    timeZone: () -> TimeZone,
) : BaseViewModel<DateConverterState, DateConverterIntent, DateConverterEffect>(DateConverterState()) {
    private var convertJob: Job? = null
    private val trackedDirections = mutableSetOf<ConvertDirectionValue>()

    init {
        val today = clock.now().toLocalDateTime(timeZone()).date
        val lunar = LunarCalendar.dayOf(today).lunar
        updateState {
            copy(
                direction = ConvertDirectionValue.entries.firstOrNull { it.id == direction } ?: ConvertDirectionValue.SOLAR_TO_LUNAR,
                solarInput = today,
                lunarInput = lunarInput(lunar.day, lunar.month, lunar.year, lunar.isLeapMonth),
                lunarYearLabels = (MonthGridUiModel.FIRST_YEAR..MonthGridUiModel.LAST_YEAR).map { year ->
                    "${canChiName(LunarCalendar.yearCanChi(year))} $year"
                },
            )
        }
        convert(isUserChange = false, settleMillis = 0)
    }

    override fun onIntent(intent: DateConverterIntent) = when (intent) {
        is DateConverterIntent.SelectDirection -> selectDirection(intent.direction)
        is DateConverterIntent.ChangeSolarDate -> changeSolarDate(intent.day, intent.month, intent.year)
        is DateConverterIntent.ChangeLunarDate -> changeLunarDate(intent.day, intent.month, intent.year)
        is DateConverterIntent.ToggleLeapMonth -> toggleLeapMonth(intent.isEnabled)
        DateConverterIntent.SelectLastDayOfMonth -> selectLastDayOfMonth()
        DateConverterIntent.NavigateToDeceasedForm -> navigateToDeceasedForm()
        DateConverterIntent.NavigateToEventForm -> navigateToEventForm()
        DateConverterIntent.NavigateBack -> sendEffect(DateConverterEffect.NavigateBack)
    }

    private fun selectDirection(direction: ConvertDirectionValue) {
        val current = state.value
        if (current.direction == direction) return
        val result = current.result
        when (direction) {
            ConvertDirectionValue.LUNAR_TO_SOLAR -> updateState {
                copy(
                    direction = direction,
                    lunarInput = result?.let { lunarInput(it.lunarDay, it.lunarMonth, it.lunarYear, it.isLeapMonth) } ?: lunarInput,
                )
            }
            ConvertDirectionValue.SOLAR_TO_LUNAR -> {
                val input = current.lunarInput
                val solar = result?.solar
                    ?: LunarCalendar.toSolar(LunarDate(1, input.month, input.year, input.isLeapMonth))
                    ?: current.solarInput
                updateState { copy(direction = direction, solarInput = solar) }
            }
        }
        convert(isUserChange = false, settleMillis = 0)
    }

    private fun changeSolarDate(day: Int, month: Int, year: Int) {
        if (year !in MonthGridUiModel.FIRST_YEAR..MonthGridUiModel.LAST_YEAR || month !in 1..12) return
        val first = LocalDate(year, month, 1)
        val lastDay = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).day
        val date = LocalDate(year, month, day.coerceIn(1, lastDay))
        if (date == state.value.solarInput) return
        updateState { copy(solarInput = date) }
        convert(isUserChange = true, settleMillis = SETTLE_MILLIS)
    }

    private fun changeLunarDate(day: Int, month: Int, year: Int) {
        if (year !in MonthGridUiModel.FIRST_YEAR..MonthGridUiModel.LAST_YEAR || month !in 1..12 || day !in 1..30) return
        val current = state.value.lunarInput
        if (current.day == day && current.month == month && current.year == year) return
        updateState { copy(lunarInput = lunarInput(day, month, year, current.isLeapMonth)) }
        convert(isUserChange = true, settleMillis = SETTLE_MILLIS)
    }

    private fun toggleLeapMonth(isEnabled: Boolean) {
        val input = state.value.lunarInput
        if (!input.canToggleLeapMonth || input.isLeapMonth == isEnabled) return
        updateState { copy(lunarInput = lunarInput.copy(isLeapMonth = isEnabled)) }
        convert(isUserChange = true, settleMillis = 0)
    }

    private fun selectLastDayOfMonth() {
        val error = state.value.error as? ConvertErrorUiModel.DateNotExisting ?: return
        updateState { copy(lunarInput = lunarInput.copy(day = error.monthLength)) }
        convert(isUserChange = true, settleMillis = 0)
    }

    private fun convert(isUserChange: Boolean, settleMillis: Long) {
        convertJob?.cancel()
        convertJob = viewModelScope.launch {
            if (settleMillis > 0) delay(settleMillis)
            val current = state.value
            when (current.direction) {
                ConvertDirectionValue.SOLAR_TO_LUNAR -> {
                    val date = current.solarInput ?: return@launch
                    convertSolarToLunarUseCase(date)
                        .onSuccess { day -> showResult(day.toConvertResultUiModel(), isUserChange) }
                        .onFailure { e -> log(tag).w(e) { "Convert $date failed" } }
                }
                ConvertDirectionValue.LUNAR_TO_SOLAR -> {
                    val input = current.lunarInput
                    convertLunarToSolarUseCase(LunarDate(input.day, input.month, input.year, input.isLeapMonth))
                        .onSuccess { conversion ->
                            when (conversion) {
                                is LunarConversion.Found -> showResult(conversion.day.toConvertResultUiModel(), isUserChange)
                                is LunarConversion.DateNotExisting -> showError(dateNotExisting(input, conversion.monthLength))
                                is LunarConversion.LeapMonthNotInYear ->
                                    showError(ConvertErrorUiModel.LeapMonthNotInYear(input.month, input.yearCanChi))
                            }
                        }
                        .onFailure { e -> log(tag).w(e) { "Convert lunar $input failed" } }
                }
            }
        }
    }

    private fun showResult(result: ConvertResultUiModel, isUserChange: Boolean) {
        updateState { copy(result = result, error = null) }
        val direction = state.value.direction
        if (isUserChange && trackedDirections.add(direction)) {
            analytics.track(EVENT_DATE_CONVERT, mapOf("direction" to direction.id))
        }
    }

    private fun showError(error: ConvertErrorUiModel) {
        val isNew = state.value.error != error
        updateState { copy(result = null, error = error) }
        if (isNew) sendEffect(DateConverterEffect.RejectDate)
    }

    private fun dateNotExisting(input: LunarInputUiModel, monthLength: Int): ConvertErrorUiModel.DateNotExisting {
        val lastDay = LunarCalendar.toSolar(LunarDate(monthLength, input.month, input.year, input.isLeapMonth))
        return ConvertErrorUiModel.DateNotExisting(
            monthName = lunarMonthName(input.month, input.isLeapMonth),
            yearCanChi = input.yearCanChi,
            monthLength = monthLength,
            isLastMonthOfYear = input.month == 12,
            lastDaySolar = lastDay,
            lastDayWeekdayName = lastDay?.let(::weekdayName).orEmpty(),
        )
    }

    private fun navigateToDeceasedForm() {
        val current = state.value
        if (!current.canCreate) return
        val result = current.result ?: return
        val effect = when (current.direction) {
            ConvertDirectionValue.SOLAR_TO_LUNAR ->
                DateConverterEffect.NavigateToDeceasedForm(result.lunarDay, result.lunarMonth, result.lunarYear, result.isLeapMonth)
            ConvertDirectionValue.LUNAR_TO_SOLAR -> current.lunarInput.let {
                DateConverterEffect.NavigateToDeceasedForm(it.day, it.month, it.year, it.isLeapMonth)
            }
        }
        sendEffect(effect)
    }

    private fun navigateToEventForm() {
        val current = state.value
        if (!current.canCreate) return
        val date = when (current.direction) {
            ConvertDirectionValue.SOLAR_TO_LUNAR -> current.solarInput
            ConvertDirectionValue.LUNAR_TO_SOLAR -> current.result?.solar
        } ?: return
        sendEffect(DateConverterEffect.NavigateToEventForm(date.toString()))
    }

    private fun lunarInput(day: Int, month: Int, year: Int, isLeapMonth: Boolean): LunarInputUiModel {
        val leapMonth = LunarCalendar.leapMonthOf(year)
        return LunarInputUiModel(
            day = day,
            month = month,
            year = year,
            yearCanChi = canChiName(LunarCalendar.yearCanChi(year)),
            isLeapMonth = isLeapMonth && leapMonth == month,
            yearLeapMonth = leapMonth,
        )
    }

    companion object {
        const val EVENT_DATE_CONVERT = "date_convert"
        const val SETTLE_MILLIS = 120L
    }
}
