package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.calendar.Chi
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toDayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

class TodayViewModel(
    private val getCalendarDayUseCase: GetCalendarDayUseCase,
    private val observeUpcomingUseCase: ObserveUpcomingUseCase,
    private val observeDayItemsUseCase: ObserveDayItemsUseCase,
    private val dataStoreManager: DataStoreManager,
    private val permissionManager: PermissionManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<TodayState, TodayIntent, TodayEffect>(TodayState()) {
    private var currentHour: Chi = LunarCalendar.hourChi(now().time)
    private var dayJob: Job? = null
    private var dayItemsJob: Job? = null
    private var upcomingJob: Job? = null

    init {
        val today = now().date
        updateState { copy(day = day.copy(today = today, selectedDate = today)) }
        loadDay(today)
        observeUpcoming(today)
        observePracticeFirst()
        runClock()
    }

    override fun onIntent(intent: TodayIntent) = when (intent) {
        is TodayIntent.Day -> onDayIntent(intent)
        is TodayIntent.Upcoming -> onUpcomingIntent(intent)
    }

    private fun onDayIntent(intent: TodayIntent.Day) {
        when (intent) {
            TodayIntent.Day.SelectPreviousDay -> selectDate(-1, SOURCE_SWIPE)
            TodayIntent.Day.SelectNextDay -> selectDate(1, SOURCE_SWIPE)
            TodayIntent.Day.SelectToday -> selectToday()
            TodayIntent.Day.TickClock -> tickClock()
            TodayIntent.Day.ReloadDay -> reloadDay()
            TodayIntent.Day.NavigateToDayDetail -> navigateToDayDetail()
        }
    }

    private fun onUpcomingIntent(intent: TodayIntent.Upcoming) {
        when (intent) {
            is TodayIntent.Upcoming.OpenUpcomingItem -> openUpcomingItem(intent.item)
            TodayIntent.Upcoming.NavigateToInstrument -> send(TodayEffect.Upcoming.NavigateToInstrument)
            TodayIntent.Upcoming.NavigateToSutras -> send(TodayEffect.Upcoming.NavigateToSutras)
            TodayIntent.Upcoming.NavigateToMeditationSetup -> send(TodayEffect.Upcoming.NavigateToMeditationSetup)
            TodayIntent.Upcoming.NavigateToSettings -> send(TodayEffect.Upcoming.NavigateToSettings)
            TodayIntent.Upcoming.NavigateToEventForm -> navigateToEventForm()
        }
    }

    private fun selectDate(offsetDays: Int, source: String) {
        val selected = state.value.day.selectedDate ?: return
        val date = selected.plus(offsetDays, DateTimeUnit.DAY)
        if (date < MIN_DATE || date > MAX_DATE) return
        showDate(date, source)
    }

    private fun selectToday() {
        val today = state.value.day.today ?: return
        if (state.value.day.selectedDate == today) return
        showDate(today, SOURCE_TODAY)
    }

    private fun showDate(date: LocalDate, source: String) {
        val today = state.value.day.today ?: return
        updateState { copy(day = day.copy(selectedDate = date)) }
        loadDay(date)
        analytics.track(EVENT_DAY_VIEW, mapOf("source" to source, "offset_days" to today.daysUntil(date)))
    }

    private fun reloadDay() {
        val date = state.value.day.selectedDate ?: return
        updateState { copy(isLoading = true, hasError = false) }
        loadDay(date)
    }

    private fun loadDay(date: LocalDate) {
        dayJob?.cancel()
        dayJob = viewModelScope.launch {
            getCalendarDayUseCase(date)
                .onSuccess { info ->
                    val isToday = date == state.value.day.today
                    updateState {
                        copy(
                            isLoading = false,
                            hasError = false,
                            quote = if (isToday) info.quote?.toUiModel() else quote,
                            day = day.copy(leaf = info.toDayLeafUiModel(currentHour.takeIf { isToday })),
                        )
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read day $date failed" }
                    updateState { copy(isLoading = false, hasError = true, day = day.copy(leaf = null)) }
                }
        }
        observeDayItems(date)
    }

    private fun observeDayItems(date: LocalDate) {
        dayItemsJob?.cancel()
        val today = state.value.day.today ?: return
        updateState { copy(day = day.copy(dayItems = emptyList())) }
        if (date == today) return
        dayItemsJob = viewModelScope.launch {
            observeDayItemsUseCase(date, includeMoonDays = true).collectCatching(
                block = { items -> updateState { copy(day = day.copy(dayItems = items.map { it.toUiModel(today, null) })) } },
                catch = { e -> log(tag).w(e) { "Observe items of $date failed" } },
            )
        }
    }

    private fun observeUpcoming(today: LocalDate) {
        upcomingJob?.cancel()
        upcomingJob = viewModelScope.launch {
            combine(observeUpcomingUseCase(today, UPCOMING_LIMIT), moonReminderTime()) { items, reminderTime ->
                items.map { it.toUiModel(today, reminderTime) }
            }.collectCatching(
                block = { items -> updateState { copy(upcoming = upcoming.copy(items = items)) } },
                catch = { e -> log(tag).w(e) { "Observe upcoming failed" } },
            )
        }
    }

    private fun moonReminderTime(): Flow<String?> =
        combine(dataStoreManager.notification.filterNotNull(), permissionManager.notification) { prefs, status ->
            prefs.moonDayTime.takeIf { prefs.isMoonDaysEnabled && status == PermissionStatus.GRANTED }?.let(::time24)
        }.distinctUntilChanged()

    private fun observePracticeFirst() {
        viewModelScope.launch {
            dataStoreManager.appShell
                .filterNotNull()
                .map { it.interest == INTEREST_PRACTICE }
                .distinctUntilChanged()
                .collectCatching(
                    block = { isPracticeFirst -> updateState { copy(isPracticeFirst = isPracticeFirst) } },
                    catch = { e -> log(tag).w(e) { "Observe interest failed" } },
                )
        }
    }

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(untilNextBoundary())
                tickClock()
            }
        }
    }

    private fun tickClock() {
        val now = now()
        val hour = LunarCalendar.hourChi(now.time)
        val day = state.value.day
        if (now.date == day.today && hour == currentHour) return
        currentHour = hour
        if (now.date != day.today) {
            val selected = if (day.selectedDate == day.today) now.date else day.selectedDate ?: now.date
            updateState { copy(day = this.day.copy(today = now.date, selectedDate = selected)) }
            observeUpcoming(now.date)
            loadDay(selected)
        } else if (day.selectedDate == day.today) {
            updateState { copy(day = this.day.copy(leaf = this.day.leaf?.copy(currentHourIndex = hour.ordinal))) }
        }
    }

    private fun untilNextBoundary(): Duration {
        val instant = clock.now()
        val zone = timeZone()
        val local = instant.toLocalDateTime(zone)
        val nextHour = if (local.hour % 2 == 1) local.hour + 2 else local.hour + 1
        val boundary = if (nextHour >= HOURS_PER_DAY) {
            local.date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone)
        } else {
            LocalDateTime(local.date, LocalTime(nextHour, 0)).toInstant(zone)
        }
        return boundary - instant
    }

    private fun navigateToDayDetail() {
        val date = state.value.day.selectedDate ?: return
        send(TodayEffect.Day.NavigateToDayDetail(date.toString()))
    }

    private fun navigateToEventForm() {
        val date = state.value.day.selectedDate ?: return
        send(TodayEffect.Upcoming.NavigateToEventForm(eventId = null, dateIso = date.toString()))
    }

    private fun openUpcomingItem(item: UpcomingUiModel) {
        val targetId = item.targetId ?: return
        val effect = when (item.kind) {
            UpcomingKindValue.MUNG1, UpcomingKindValue.RAM ->
                TodayEffect.Upcoming.NavigateToPrayer(targetId, item.date.toString())
            UpcomingKindValue.OCCASION -> TodayEffect.Upcoming.NavigateToFestival(targetId)
            UpcomingKindValue.ANNIVERSARY ->
                targetId.toLongOrNull()?.let { TodayEffect.Upcoming.NavigateToMemorial(it) }
            UpcomingKindValue.EVENT ->
                targetId.toLongOrNull()?.let { TodayEffect.Upcoming.NavigateToEventForm(eventId = it, dateIso = null) }
        }
        if (effect != null) send(effect)
    }

    private fun send(effect: TodayEffect) {
        viewModelScope.launch { sendEffect(effect) }
    }

    private fun now(): LocalDateTime = clock.now().toLocalDateTime(timeZone())

    companion object {
        val MIN_DATE = LocalDate(1900, 1, 31)
        val MAX_DATE = LocalDate(2100, 12, 31)
        const val UPCOMING_LIMIT = 3
        const val EVENT_DAY_VIEW = "day_view"
        const val SOURCE_SWIPE = "swipe"
        const val SOURCE_TODAY = "today"
        private const val INTEREST_PRACTICE = "practice"
        private const val HOURS_PER_DAY = 24
    }
}
