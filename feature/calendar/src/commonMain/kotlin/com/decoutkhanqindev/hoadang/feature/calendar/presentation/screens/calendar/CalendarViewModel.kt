package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.solarTermName
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveDayAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.StubSubtitleUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toDayStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toEventCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toLunarMonthUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toMemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toMonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toUpcomingStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

class CalendarViewModel(
    private val observeMonthGridUseCase: ObserveMonthGridUseCase,
    private val getCalendarDayUseCase: GetCalendarDayUseCase,
    private val observeDayItemsUseCase: ObserveDayItemsUseCase,
    private val observeDayAnniversariesUseCase: ObserveDayAnniversariesUseCase,
    private val observeUpcomingUseCase: ObserveUpcomingUseCase,
    private val observeAnniversariesUseCase: ObserveAnniversariesUseCase,
    private val portraitManager: PortraitManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<CalendarState, CalendarIntent, CalendarEffect>(CalendarState()) {
    private var gridJob: Job? = null
    private var dayJob: Job? = null
    private var nearestJob: Job? = null
    private var pickerJob: Job? = null
    private val photos = mutableMapOf<String, ImageBitmap?>()

    init {
        val today = now().date
        updateState { copy(month = month.copy(today = today)) }
        showMonth(today.year, today.month.number, today)
        observeNearest(today)
        runClock()
    }

    override fun onIntent(intent: CalendarIntent) = when (intent) {
        is CalendarIntent.Month -> onMonthIntent(intent)
        is CalendarIntent.Picker -> onPickerIntent(intent)
        is CalendarIntent.Open -> onOpenIntent(intent)
        CalendarIntent.Retry -> retry()
    }

    private fun onMonthIntent(intent: CalendarIntent.Month) = when (intent) {
        is CalendarIntent.Month.SelectDay -> selectDay(intent.date)
        CalendarIntent.Month.ShowPreviousMonth -> showAdjacentMonth(-1)
        CalendarIntent.Month.ShowNextMonth -> showAdjacentMonth(1)
        CalendarIntent.Month.SelectToday -> selectToday()
        CalendarIntent.Month.TickClock -> tickClock()
    }

    private fun onPickerIntent(intent: CalendarIntent.Picker) = when (intent) {
        CalendarIntent.Picker.ShowMonthYearPicker -> {
            val month = state.value.month
            showPicker(month.displayYear, month.displayMonth)
        }
        CalendarIntent.Picker.DismissMonthYearPicker -> {
            pickerJob?.cancel()
            updateState { copy(picker = picker.copy(showMonthYearPicker = false)) }
        }
        is CalendarIntent.Picker.ChangePickerMonth -> changePicker(state.value.picker.year, intent.month)
        is CalendarIntent.Picker.ChangePickerYear -> changePicker(intent.year, state.value.picker.month)
        CalendarIntent.Picker.SelectCurrentMonth -> state.value.month.today?.let { changePicker(it.year, it.month.number) } ?: Unit
        CalendarIntent.Picker.ConfirmMonthYear -> confirmMonthYear()
    }

    private fun showPicker(year: Int, month: Int) {
        updateState { copy(picker = picker.copy(showMonthYearPicker = true)) }
        changePicker(year, month)
    }

    private fun changePicker(year: Int, month: Int) {
        if (!isInRange(year, month)) return
        val today = state.value.month.today ?: return
        updateState { copy(picker = picker.copy(year = year, month = month)) }
        pickerJob?.cancel()
        pickerJob = viewModelScope.launch {
            suspendRunCatching { observeMonthGridUseCase(year, month, today).first().lunarMonths }
                .onSuccess { months ->
                    updateState { copy(picker = picker.copy(lunarMonths = months.map { it.toLunarMonthUiModel() })) }
                }
                .onFailure { e -> log(tag).w(e) { "Read lunar months of $year-$month failed" } }
        }
    }

    private fun confirmMonthYear() {
        val picker = state.value.picker
        val month = state.value.month
        updateState { copy(picker = this.picker.copy(showMonthYearPicker = false)) }
        if (picker.year == month.displayYear && picker.month == month.displayMonth) return
        val today = month.today
        val selected = if (today != null && today.year == picker.year && today.month.number == picker.month) {
            today
        } else {
            LocalDate(picker.year, picker.month, 1)
        }
        showMonth(picker.year, picker.month, selected)
    }

    private fun onOpenIntent(intent: CalendarIntent.Open) = when (intent) {
        CalendarIntent.Open.NavigateToDayDetail -> navigateToDayDetail()
        is CalendarIntent.Open.NavigateToMemorial -> sendEffect(CalendarEffect.Open.NavigateToMemorial(intent.deceasedId))
        is CalendarIntent.Open.NavigateToEventForm -> sendEffect(CalendarEffect.Open.NavigateToEventForm(intent.eventId))
        is CalendarIntent.Open.NavigateToFestival -> sendEffect(CalendarEffect.Open.NavigateToFestival(intent.occasionId))
        CalendarIntent.Open.NavigateToHolidays -> sendEffect(CalendarEffect.Open.NavigateToHolidays)
        CalendarIntent.Open.NavigateToDateConverter -> sendEffect(CalendarEffect.Open.NavigateToDateConverter)
        CalendarIntent.Open.NavigateToMemorials -> sendEffect(CalendarEffect.Open.NavigateToMemorials)
    }

    private fun selectDay(date: LocalDate) {
        val month = state.value.month
        if (month.selectedDate == date) return
        if (date.year == month.displayYear && date.month.number == month.displayMonth) {
            updateState { copy(month = this.month.copy(selectedDate = date, grid = this.month.grid?.withSelected(date))) }
            loadDay(date)
        } else if (isInRange(date.year, date.month.number)) {
            showMonth(date.year, date.month.number, date)
        }
    }

    private fun showAdjacentMonth(step: Int) {
        val month = state.value.month
        val first = LocalDate(month.displayYear, month.displayMonth, 1).plus(step, DateTimeUnit.MONTH)
        if (!isInRange(first.year, first.month.number)) return
        val today = month.today
        val selected = if (today != null && today.year == first.year && today.month == first.month) today else first
        showMonth(first.year, first.month.number, selected)
    }

    private fun selectToday() {
        val today = state.value.month.today ?: return
        if (state.value.month.selectedDate == today) return
        selectDay(today)
    }

    private fun showMonth(year: Int, month: Int, selected: LocalDate) {
        updateState {
            copy(
                month = this.month.copy(
                    displayYear = year,
                    displayMonth = month,
                    selectedDate = selected,
                    grid = this.month.grid?.takeIf { it.year == year && it.month == month }?.withSelected(selected),
                ),
            )
        }
        observeGrid()
        loadDay(selected)
    }

    private fun observeGrid() {
        val month = state.value.month
        val today = month.today ?: return
        val year = month.displayYear
        val monthNumber = month.displayMonth
        gridJob?.cancel()
        gridJob = viewModelScope.launch {
            observeMonthGridUseCase(year, monthNumber, today).collectCatching(
                block = { grid ->
                    updateState {
                        copy(
                            isLoading = false,
                            hasError = false,
                            month = this.month.copy(grid = grid.toMonthGridUiModel(this.month.selectedDate)),
                        )
                    }
                },
                catch = { e ->
                    log(tag).w(e) { "Observe month grid $year-$monthNumber failed" }
                    updateState { copy(isLoading = false, hasError = true) }
                },
            )
        }
    }

    private fun loadDay(date: LocalDate) {
        val today = state.value.month.today ?: return
        dayJob?.cancel()
        dayJob = viewModelScope.launch {
            getCalendarDayUseCase(date)
                .onSuccess { info ->
                    val stub = info.day.toDayStubUiModel(subtitleOf(info, today))
                    updateState { copy(month = month.copy(selectedDay = stub)) }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read day $date failed" }
                    updateState { copy(month = month.copy(selectedDay = null)) }
                }
            combine(
                observeDayAnniversariesUseCase(date, today).map { anniversaries ->
                    anniversaries.map { it.toMemorialCardUiModel(it.deceased.photoPath?.let { path -> photos.getOrPut(path) { portraitManager.load(path) } }) }
                },
                observeDayItemsUseCase(date),
            ) { memorials, items ->
                memorials.map { DayItemUiModel.Memorial(it) } +
                    items.filter { it.kind == UpcomingKind.EVENT }.mapNotNull { it.toEventCardUiModel() }.map { DayItemUiModel.Event(it) } +
                    items.filter { it.kind == UpcomingKind.OCCASION && it.targetId != null }
                        .map { DayItemUiModel.Occasion(it.targetId.orEmpty(), it.title, it.subtitle) }
            }.collectCatching(
                block = { items -> updateState { copy(month = month.copy(dayItems = items)) } },
                catch = { e -> log(tag).w(e) { "Observe items of $date failed" } },
            )
        }
    }

    private suspend fun subtitleOf(info: DayInfo, today: LocalDate): StubSubtitleUiModel {
        val term = solarTermName(info.day.solarTerm)
        val days = today.daysUntil(info.day.date)
        if (days != 0) return StubSubtitleUiModel.DaysFromToday(days, term)
        val tomorrow = info.day.date.plus(1, DateTimeUnit.DAY)
        val lunar = LunarCalendar.dayOf(tomorrow).lunar
        if (lunar.day == 1 || lunar.day == 15) {
            return StubSubtitleUiModel.Tomorrow("${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)}")
        }
        val occasion = suspendRunCatching { observeDayItemsUseCase(tomorrow).first() }
            .onFailure { e -> log(tag).w(e) { "Read items of $tomorrow failed" } }
            .getOrNull()
            ?.firstOrNull { it.kind == UpcomingKind.OCCASION }
        return occasion?.let { StubSubtitleUiModel.Tomorrow(it.title) } ?: StubSubtitleUiModel.SolarTerm(term)
    }

    private fun observeNearest(today: LocalDate) {
        nearestJob?.cancel()
        nearestJob = viewModelScope.launch {
            combine(
                observeUpcomingUseCase(today, limit = 1, kinds = setOf(UpcomingKind.ANNIVERSARY, UpcomingKind.EVENT)),
                observeAnniversariesUseCase(today),
            ) { items, anniversaries -> items.firstOrNull()?.toUpcomingStubUiModel(today, anniversaries) }
                .collectCatching(
                    block = { nearest -> updateState { copy(month = month.copy(nearestItem = nearest)) } },
                    catch = { e -> log(tag).w(e) { "Observe nearest item failed" } },
                )
        }
    }

    private fun navigateToDayDetail() {
        val month = state.value.month
        val date = month.selectedDate ?: return
        val today = month.today ?: return
        analytics.track(EVENT_DAY_VIEW, mapOf("source" to SOURCE_CALENDAR, "offset_days" to today.daysUntil(date)))
        sendEffect(CalendarEffect.Open.NavigateToDayDetail(date.toString()))
    }

    private fun retry() {
        val selected = state.value.month.selectedDate ?: return
        updateState { copy(isLoading = true, hasError = false) }
        observeGrid()
        loadDay(selected)
    }

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(untilMidnight())
                tickClock()
            }
        }
    }

    private fun tickClock() {
        val today = now().date
        val month = state.value.month
        val previous = month.today ?: return
        if (today == previous) return
        val selected = if (month.selectedDate == previous) today else month.selectedDate ?: today
        updateState { copy(month = this.month.copy(today = today)) }
        showMonth(selected.year, selected.month.number, selected)
        observeNearest(today)
    }

    private fun untilMidnight(): Duration {
        val instant = clock.now()
        val zone = timeZone()
        return instant.toLocalDateTime(zone).date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone) - instant
    }

    private fun isInRange(year: Int, month: Int): Boolean =
        year * 12 + month in MonthGridUiModel.FIRST_YEAR * 12 + 1..MonthGridUiModel.LAST_YEAR * 12 + 12

    private fun now(): LocalDateTime = clock.now().toLocalDateTime(timeZone())

    companion object {
        const val EVENT_DAY_VIEW = "day_view"
        const val SOURCE_CALENDAR = "calendar"
    }
}
