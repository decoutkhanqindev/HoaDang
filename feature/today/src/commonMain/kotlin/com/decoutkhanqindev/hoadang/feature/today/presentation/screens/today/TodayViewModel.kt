package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMonth
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetLunarMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.HideReminderCardUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.ShareKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.firstDayText
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.lastDay
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.lastDayText
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toPickerCells
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toPickerLunarMonths
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.withSelected
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toDayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayPickerState
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayShareState
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_save_failed
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_saved
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_share_failed
import com.decoutkhanqindev.hoadang.feature.today.resources.today_reminders_enabled
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

class TodayViewModel(
    private val getCalendarDayUseCase: GetCalendarDayUseCase,
    private val observeUpcomingUseCase: ObserveUpcomingUseCase,
    private val observeDayItemsUseCase: ObserveDayItemsUseCase,
    private val observeMonthGridUseCase: ObserveMonthGridUseCase,
    private val getLunarMonthGridUseCase: GetLunarMonthGridUseCase,
    private val observeAppShellSettingsUseCase: ObserveAppShellSettingsUseCase,
    private val hideReminderCardUseCase: HideReminderCardUseCase,
    private val observeReminderSettingsUseCase: ObserveReminderSettingsUseCase,
    private val permissionManager: PermissionManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<TodayState, TodayIntent, TodayEffect>(TodayState()) {
    private var currentHour: Chi = LunarCalendar.hourChi(now().time)
    private var dayJob: Job? = null
    private var dayItemsJob: Job? = null
    private var upcomingJob: Job? = null
    private var pickerJob: Job? = null
    private var pickerLunarMonth: LunarMonth? = null
    private var isPickerGridReady = false
    private var reminderCardJob: Job? = null

    init {
        val today = now().date
        updateState { copy(day = day.copy(today = today, selectedDate = today)) }
        loadDay(today)
        observeUpcoming(today)
        observeReminderCard(today)
        observePracticeFirst()
        runClock()
    }

    override fun onIntent(intent: TodayIntent) = when (intent) {
        is TodayIntent.Day -> onDayIntent(intent)
        is TodayIntent.Picker -> onPickerIntent(intent)
        is TodayIntent.Share -> onShareIntent(intent)
        is TodayIntent.Upcoming -> onUpcomingIntent(intent)
        is TodayIntent.Reminder -> onReminderIntent(intent)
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

    private fun onPickerIntent(intent: TodayIntent.Picker) {
        when (intent) {
            TodayIntent.Picker.ShowDatePicker -> showDatePicker()
            TodayIntent.Picker.DismissDatePicker -> updateState { copy(picker = picker.copy(showDatePicker = false)) }
            is TodayIntent.Picker.ChangePickerMode -> changePickerMode(intent.isLunar)
            is TodayIntent.Picker.ChangePickerMonth -> changePickerMonth(intent.offset)
            is TodayIntent.Picker.SelectPickerDate -> if (isPickerGridReady) selectPickerDate(intent.date)
            TodayIntent.Picker.SelectPickerToday -> state.value.day.today?.let(::selectPickerDate)
            TodayIntent.Picker.ConfirmPickerDate -> confirmPickerDate()
        }
    }

    private fun onShareIntent(intent: TodayIntent.Share) {
        when (intent) {
            TodayIntent.Share.ShowShareDay -> if (state.value.day.leaf != null) {
                updateState { copy(share = share.copy(showShareDay = true)) }
            }
            TodayIntent.Share.DismissShareDay -> updateState { copy(share = TodayShareState()) }
            TodayIntent.Share.ShowShareQuote -> if (state.value.quote != null) {
                updateState { copy(share = share.copy(showShareQuote = true)) }
            }
            TodayIntent.Share.DismissShareQuote -> updateState { copy(share = TodayShareState()) }
            TodayIntent.Share.ShareImage -> prepareImage(ACTION_SHARE)
            TodayIntent.Share.SaveImage -> prepareImage(ACTION_SAVE)
            is TodayIntent.Share.ShareImageResult -> imageShareResult(intent.isSuccess)
            is TodayIntent.Share.SaveImageResult -> imageSaved(intent.isSuccess)
        }
    }

    private fun prepareImage(action: String) {
        val share = state.value.share
        if (share.isPreparingImage || !share.showShareDay && !share.showShareQuote) return
        val kind = if (share.showShareQuote) ShareKindValue.QUOTE else ShareKindValue.DAY
        updateState { copy(share = this.share.copy(isPreparingImage = true)) }
        analytics.track(EVENT_SHARE_DAY, mapOf("kind" to kind.id, "action" to action))
        sendEffect(
            if (action == ACTION_SHARE) TodayEffect.Share.ShareImage(kind) else TodayEffect.Share.SaveImage(kind),
        )
    }

    private fun imageShareResult(isSuccess: Boolean) {
        if (isSuccess) {
            updateState { copy(share = share.copy(isPreparingImage = false)) }
        } else {
            updateState { copy(share = TodayShareState()) }
            sendEffect(TodayEffect.ShowMessage(Res.string.today_image_share_failed))
        }
    }

    private fun imageSaved(isSuccess: Boolean) {
        updateState { copy(share = TodayShareState()) }
        sendEffect(TodayEffect.ShowMessage(if (isSuccess) Res.string.today_image_saved else Res.string.today_image_save_failed))
    }

    private fun onUpcomingIntent(intent: TodayIntent.Upcoming) {
        when (intent) {
            is TodayIntent.Upcoming.OpenUpcomingItem -> openUpcomingItem(intent.item)
            TodayIntent.Upcoming.NavigateToInstrument -> sendEffect(TodayEffect.Upcoming.NavigateToInstrument)
            TodayIntent.Upcoming.NavigateToSutras -> sendEffect(TodayEffect.Upcoming.NavigateToSutras)
            TodayIntent.Upcoming.NavigateToMeditationSetup -> sendEffect(TodayEffect.Upcoming.NavigateToMeditationSetup)
            TodayIntent.Upcoming.NavigateToSettings -> sendEffect(TodayEffect.Upcoming.NavigateToSettings)
            TodayIntent.Upcoming.NavigateToEventForm -> navigateToEventForm()
        }
    }

    private fun onReminderIntent(intent: TodayIntent.Reminder) {
        when (intent) {
            TodayIntent.Reminder.ConfirmEnableReminders -> confirmEnableReminders()
            is TodayIntent.Reminder.NotificationPermissionResult -> notificationPermissionResult(intent.isGranted)
            TodayIntent.Reminder.DismissReminderCard -> dismissReminderCard()
        }
    }

    private fun confirmEnableReminders() {
        when (permissionManager.notification.value) {
            PermissionStatus.DENIED -> sendEffect(TodayEffect.Reminder.RequestNotificationPermission)
            PermissionStatus.BLOCKED -> sendEffect(TodayEffect.Reminder.OpenNotificationSettings)
            PermissionStatus.GRANTED -> updateState { copy(reminder = reminder.copy(showReminderCard = false)) }
        }
    }

    private fun notificationPermissionResult(isGranted: Boolean) {
        if (isGranted) sendEffect(TodayEffect.ShowMessage(Res.string.today_reminders_enabled))
    }

    private fun dismissReminderCard() {
        val today = state.value.day.today ?: return
        updateState { copy(reminder = reminder.copy(showReminderCard = false)) }
        viewModelScope.launch {
            hideReminderCardUseCase(today.plus(REMINDER_CARD_HIDDEN_DAYS, DateTimeUnit.DAY))
                .onFailure { e -> log(tag).w(e) { "Hide reminder card failed" } }
        }
    }

    private fun selectDate(offsetDays: Int, source: String) {
        val selected = state.value.day.selectedDate ?: return
        val date = selected.plus(offsetDays, DateTimeUnit.DAY)
        if (date !in MIN_DATE..MAX_DATE) return
        showDate(date, source)
    }

    private fun selectToday() {
        val today = state.value.day.today ?: return
        if (state.value.day.selectedDate == today) return
        showDate(today, SOURCE_TODAY)
    }

    private fun showDate(date: LocalDate, source: String, isFading: Boolean = false) {
        val today = state.value.day.today ?: return
        updateState { copy(day = day.copy(selectedDate = date, isLeafFading = isFading)) }
        loadDay(date)
        analytics.track(EVENT_DAY_VIEW, mapOf("source" to source, "offset_days" to today.daysUntil(date)))
    }

    private fun showDatePicker() {
        val selected = state.value.day.selectedDate ?: return
        updateState {
            copy(picker = TodayPickerState(showDatePicker = true, picker = DatePickerUiModel().withSelected(selected)))
        }
        displaySolarMonth(selected.year, selected.month.number)
    }

    private fun changePickerMode(isLunar: Boolean) {
        val selected = state.value.picker.picker.selected ?: return
        if (isLunar) displayLunarMonth(selected) else displaySolarMonth(selected.year, selected.month.number)
    }

    private fun changePickerMonth(offset: Int) {
        val picker = state.value.picker.picker
        if (offset < 0 && !picker.isPreviousEnabled || offset > 0 && !picker.isNextEnabled) return
        when (picker.mode) {
            DatePickerModeValue.SOLAR -> {
                val month = LocalDate(picker.displayYear, picker.displayMonth, 1).plus(offset, DateTimeUnit.MONTH)
                displaySolarMonth(month.year, month.month.number)
            }
            DatePickerModeValue.LUNAR -> {
                val current = pickerLunarMonth ?: return
                val date = if (offset > 0) {
                    current.lastDay().plus(1, DateTimeUnit.DAY)
                } else {
                    current.firstDay.minus(1, DateTimeUnit.DAY)
                }
                displayLunarMonth(date)
            }
        }
    }

    private fun selectPickerDate(date: LocalDate) {
        if (date !in MIN_DATE..MAX_DATE) return
        val picker = state.value.picker.picker
        updateState { copy(picker = this.picker.copy(picker = this.picker.picker.withSelected(date))) }
        if (picker.cells.any { it.date == date && it.isInMonth }) return
        when (picker.mode) {
            DatePickerModeValue.SOLAR -> displaySolarMonth(date.year, date.month.number)
            DatePickerModeValue.LUNAR -> displayLunarMonth(date)
        }
    }

    private fun confirmPickerDate() {
        val selected = state.value.picker.picker.selected
        updateState { copy(picker = picker.copy(showDatePicker = false)) }
        if (selected != null && selected != state.value.day.selectedDate) {
            showDate(selected, SOURCE_PICKER, isFading = true)
        }
    }

    private fun displaySolarMonth(year: Int, month: Int) {
        pickerJob?.cancel()
        isPickerGridReady = false
        val today = state.value.day.today ?: return
        val first = LocalDate(year, month, 1)
        updateState {
            copy(
                picker = picker.copy(
                    picker = picker.picker.copy(
                        mode = DatePickerModeValue.SOLAR,
                        displayYear = year,
                        displayMonth = month,
                        isLeapMonth = false,
                        isPreviousEnabled = first > MIN_DATE,
                        isNextEnabled = first.plus(1, DateTimeUnit.MONTH) <= MAX_DATE,
                    ),
                ),
            )
        }
        pickerJob = viewModelScope.launch {
            observeMonthGridUseCase(year, month, today).collectCatching(
                block = { grid ->
                    isPickerGridReady = true
                    updateState {
                        copy(
                            picker = picker.copy(
                                picker = picker.picker.copy(
                                    cells = grid.toPickerCells(),
                                    lunarMonths = grid.toPickerLunarMonths(),
                                ),
                            ),
                        )
                    }
                },
                catch = { e -> log(tag).w(e) { "Observe month $year-$month failed" } },
            )
        }
    }

    private fun displayLunarMonth(date: LocalDate) {
        pickerJob?.cancel()
        isPickerGridReady = false
        pickerLunarMonth = null
        updateState { copy(picker = picker.copy(picker = picker.picker.copy(mode = DatePickerModeValue.LUNAR))) }
        pickerJob = viewModelScope.launch {
            getLunarMonthGridUseCase(date)
                .onSuccess { grid ->
                    isPickerGridReady = true
                    val month = grid.month
                    pickerLunarMonth = month
                    updateState {
                        copy(
                            picker = picker.copy(
                                picker = picker.picker.copy(
                                    mode = DatePickerModeValue.LUNAR,
                                    displayYear = month.year,
                                    displayMonth = month.month,
                                    isLeapMonth = month.isLeapMonth,
                                    lunarYearName = canChiName(LunarCalendar.yearCanChi(month.year)),
                                    firstDayText = month.firstDayText(),
                                    lastDayText = month.lastDayText(),
                                    cells = grid.toPickerCells(),
                                    isPreviousEnabled = month.firstDay > MIN_DATE,
                                    isNextEnabled = month.lastDay() < MAX_DATE,
                                ),
                            ),
                        )
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Read lunar month of $date failed" } }
        }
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
        combine(observeReminderSettingsUseCase(), permissionManager.notification) { settings, status ->
            settings.moonDayTime.takeIf { settings.isMoonDaysEnabled && status == PermissionStatus.GRANTED }?.let(::time24)
        }.distinctUntilChanged()

    private fun observeReminderCard(today: LocalDate) {
        reminderCardJob?.cancel()
        reminderCardJob = viewModelScope.launch {
            combine(
                permissionManager.notification,
                observeReminderSettingsUseCase(),
                observeAppShellSettingsUseCase(),
            ) { status, reminder, appShell ->
                val hiddenUntil = appShell.reminderCardHiddenUntil
                status != PermissionStatus.GRANTED && reminder.isMoonDaysEnabled &&
                    (hiddenUntil == null || today >= hiddenUntil)
            }.distinctUntilChanged().collectCatching(
                block = { isShown -> updateState { copy(reminder = reminder.copy(showReminderCard = isShown)) } },
                catch = { e -> log(tag).w(e) { "Observe reminder card failed" } },
            )
        }
    }

    private fun observePracticeFirst() {
        viewModelScope.launch {
            observeAppShellSettingsUseCase()
                .map { it.isPracticeFirst }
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
            updateState { copy(day = this.day.copy(today = now.date, selectedDate = selected, isLeafFading = false)) }
            observeUpcoming(now.date)
            observeReminderCard(now.date)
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
        sendEffect(TodayEffect.Day.NavigateToDayDetail(date.toString()))
    }

    private fun navigateToEventForm() {
        val date = state.value.day.selectedDate ?: return
        sendEffect(TodayEffect.Upcoming.NavigateToEventForm(eventId = null, dateIso = date.toString()))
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
        if (effect != null) sendEffect(effect)
    }

    private fun now(): LocalDateTime = clock.now().toLocalDateTime(timeZone())

    companion object {
        val MIN_DATE = LocalDate(1900, 1, 31)
        val MAX_DATE = LocalDate(2100, 12, 31)
        const val UPCOMING_LIMIT = 3
        const val REMINDER_CARD_HIDDEN_DAYS = 30
        const val EVENT_DAY_VIEW = "day_view"
        const val SOURCE_SWIPE = "swipe"
        const val SOURCE_TODAY = "today"
        const val SOURCE_PICKER = "picker"
        const val EVENT_SHARE_DAY = "share_day"
        const val ACTION_SHARE = "share"
        const val ACTION_SAVE = "save"
        private const val HOURS_PER_DAY = 24
    }
}
