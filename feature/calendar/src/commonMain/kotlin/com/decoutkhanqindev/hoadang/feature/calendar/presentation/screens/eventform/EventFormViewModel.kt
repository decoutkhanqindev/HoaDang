package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFull
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventError
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInput
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventSaveResult
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetPersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SavePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.datePickerOf
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.resolve
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.withDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.eventform.EventFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class EventFormViewModel(
    private val args: EventFormArgs,
    private val getPersonalEventUseCase: GetPersonalEventUseCase,
    private val savePersonalEventUseCase: SavePersonalEventUseCase,
    private val convertLunarToSolarUseCase: ConvertLunarToSolarUseCase,
    private val convertSolarToLunarUseCase: ConvertSolarToLunarUseCase,
    clock: Clock,
    timeZone: () -> TimeZone,
) : BaseViewModel<EventFormState, EventFormIntent, EventFormEffect>(
    EventFormState(isLoading = args.eventId != null, isEditing = args.eventId != null),
) {
    private val today: LocalDate = clock.now().toLocalDateTime(timeZone()).date
    private var pickerJob: Job? = null

    init {
        val eventId = args.eventId
        val prefill = args.prefill
        when {
            eventId != null -> load(eventId)
            prefill != null -> showDate(isLunar = false, day = prefill.day, month = prefill.month.number, year = prefill.year, isLeapMonth = false)
        }
    }

    override fun onIntent(intent: EventFormIntent) = when (intent) {
        is EventFormIntent.Field -> onFieldIntent(intent)
        is EventFormIntent.Date -> onDateIntent(intent)
        is EventFormIntent.Reminder -> onReminderIntent(intent)
        is EventFormIntent.Form -> onFormIntent(intent)
    }

    private fun onFieldIntent(intent: EventFormIntent.Field) = when (intent) {
        is EventFormIntent.Field.ChangeTitle -> updateState {
            copy(hasChanges = true, fields = fields.copy(title = intent.text.take(TITLE_MAX), titleError = null))
        }
        is EventFormIntent.Field.ToggleYearly -> toggleYearly(intent.isEnabled)
    }

    private fun onDateIntent(intent: EventFormIntent.Date) = when (intent) {
        is EventFormIntent.Date.SelectCalendarType -> selectCalendarType(intent.isLunar)
        EventFormIntent.Date.ShowDatePicker -> showPicker()
        EventFormIntent.Date.DismissDatePicker -> {
            pickerJob?.cancel()
            updateState { copy(date = date.copy(picker = date.picker.copy(isVisible = false))) }
        }
        is EventFormIntent.Date.ChangePickerDate -> changePickerDate(intent.day, intent.month, intent.year)
        is EventFormIntent.Date.ToggleLeapMonth -> toggleLeapMonth(intent.isEnabled)
        EventFormIntent.Date.ConfirmDate -> confirmDate()
    }

    private fun onReminderIntent(intent: EventFormIntent.Reminder) = when (intent) {
        EventFormIntent.Reminder.ShowReminderSheet -> updateState {
            copy(reminderSheet = reminder.copy(isVisible = true, nextDate = date.nextDate, today = today))
        }
        EventFormIntent.Reminder.DismissReminderSheet -> updateState { copy(reminderSheet = reminderSheet.copy(isVisible = false)) }
        is EventFormIntent.Reminder.ChangeReminderDays -> updateState {
            copy(reminderSheet = reminderSheet.copy(daysBefore = intent.days.coerceIn(MIN_DAYS_BEFORE, MAX_DAYS_BEFORE)))
        }
        is EventFormIntent.Reminder.ChangeReminderTime -> updateState { copy(reminderSheet = reminderSheet.copy(minuteOfDay = intent.minuteOfDay)) }
        EventFormIntent.Reminder.ConfirmReminder -> updateState {
            copy(hasChanges = true, reminder = reminderSheet.copy(isVisible = false), reminderSheet = reminderSheet.copy(isVisible = false))
        }
    }

    private fun onFormIntent(intent: EventFormIntent.Form) = when (intent) {
        EventFormIntent.Form.ConfirmSave -> confirmSave()
        EventFormIntent.Form.NavigateBack -> {
            if (state.value.hasChanges) {
                updateState { copy(showDiscardConfirm = true) }
            } else {
                sendEffect(EventFormEffect.Form.NavigateBack())
            }
        }
        EventFormIntent.Form.ConfirmDiscard -> {
            updateState { copy(showDiscardConfirm = false, hasChanges = false) }
            sendEffect(EventFormEffect.Form.NavigateBack())
        }
        EventFormIntent.Form.DismissDiscard -> updateState { copy(showDiscardConfirm = false) }
        EventFormIntent.Form.ShowDeleteConfirm -> updateState { copy(showDeleteConfirm = args.eventId != null) }
        EventFormIntent.Form.DismissDeleteConfirm -> updateState { copy(showDeleteConfirm = false) }
        EventFormIntent.Form.ConfirmDelete -> confirmDelete()
    }

    private fun load(eventId: Long) {
        viewModelScope.launch {
            getPersonalEventUseCase(eventId)
                .onSuccess { event ->
                    if (event == null) {
                        sendEffect(EventFormEffect.Form.NavigateBack(EventFormEffect.Form.Message.ITEM_MISSING))
                        return@onSuccess
                    }
                    val reminder = state.value.reminder.copy(
                        daysBefore = event.reminder.daysBefore,
                        minuteOfDay = event.reminder.time.hour * 60 + event.reminder.time.minute,
                    )
                    updateState {
                        copy(isLoading = false, fields = fields.copy(title = event.title, isYearly = event.isYearly), reminder = reminder)
                    }
                    when (val date = event.date) {
                        is EventDate.Lunar -> showDate(true, date.date.day, date.date.month, date.date.year, date.date.isLeapMonth)
                        is EventDate.Solar -> showDate(false, date.date.day, date.date.month.number, date.date.year, false)
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read event $eventId failed" }
                    updateState { copy(isLoading = false) }
                }
        }
    }

    private fun eventDateOf(isLunar: Boolean, day: Int, month: Int, year: Int, isLeapMonth: Boolean): EventDate =
        if (isLunar) EventDate.Lunar(LunarDate(day, month, year, isLeapMonth)) else EventDate.Solar(LocalDate(year, month, day))

    private fun nextDateOf(date: EventDate, isYearly: Boolean): LocalDate? {
        val draft = PersonalEvent(id = 0, title = "", date = date, isYearly = isYearly, reminder = EventReminder())
        return if (isYearly) {
            draft.datesBetween(today, today.plus(NEXT_DATE_WINDOW_DAYS, DateTimeUnit.DAY)).firstOrNull()
        } else {
            when (date) {
                is EventDate.Solar -> date.date
                is EventDate.Lunar -> LunarCalendar.toSolar(date.date)
            }
        }
    }

    private fun showDate(isLunar: Boolean, day: Int, month: Int, year: Int, isLeapMonth: Boolean) {
        val isYearly = state.value.fields.isYearly
        val eventDate = eventDateOf(isLunar, day, month, year, isLeapMonth)
        val next = nextDateOf(eventDate, isYearly)
        val dateText = when {
            isLunar && isYearly -> lunarDateText(day, month, isLeapMonth)
            isLunar -> lunarFull(LunarDate(day, month, year, isLeapMonth), LunarCalendar.yearCanChi(year))
            isYearly -> "$day/$month"
            else -> solarDate(LocalDate(year, month, day))
        }
        updateState {
            copy(
                date = date.copy(
                    isLunar = isLunar,
                    hasDate = true,
                    day = day,
                    month = month,
                    year = year,
                    isLeapMonth = isLeapMonth,
                    dateText = dateText,
                    nextText = next?.let { "${weekdayName(it)} ${solarDate(it)}" },
                    nextDate = next,
                    dateError = null,
                ),
            )
        }
    }

    private fun toggleYearly(isEnabled: Boolean) {
        updateState { copy(hasChanges = true, fields = fields.copy(isYearly = isEnabled)) }
        val date = state.value.date
        if (date.hasDate) showDate(date.isLunar, date.day, date.month, date.year, date.isLeapMonth)
    }

    private fun selectCalendarType(isLunar: Boolean) {
        val date = state.value.date
        if (date.isLunar == isLunar) return
        updateState { copy(hasChanges = hasChanges || date.hasDate, date = this.date.copy(isLunar = isLunar)) }
        if (!date.hasDate) return
        val real = date.nextDate ?: return
        if (isLunar) {
            val lunar = LunarCalendar.dayOf(real).lunar
            showDate(true, lunar.day, lunar.month, lunar.year, lunar.isLeapMonth)
        } else {
            showDate(false, real.day, real.month.number, real.year, false)
        }
    }

    private fun showPicker() {
        val current = state.value
        val date = current.date
        val mode = if (date.isLunar) DatePickerModeValue.LUNAR else DatePickerModeValue.SOLAR
        val todayLunar = LunarCalendar.dayOf(today).lunar
        val picker = when {
            date.hasDate -> datePickerOf(mode, date.day, date.month, date.year, date.isLeapMonth, FIRST_YEAR, LAST_YEAR, !current.fields.isYearly)
            date.isLunar -> datePickerOf(mode, todayLunar.day, todayLunar.month, todayLunar.year, false, FIRST_YEAR, LAST_YEAR, !current.fields.isYearly)
            else -> datePickerOf(mode, today.day, today.month.number, today.year, false, FIRST_YEAR, LAST_YEAR, !current.fields.isYearly)
        }
        updateState { copy(date = this.date.copy(picker = picker)) }
        resolvePicker()
    }

    private fun changePickerDate(day: Int, month: Int, year: Int) {
        val picker = state.value.date.picker
        if (!picker.isVisible || year !in picker.firstYear..picker.lastYear || month !in 1..12) return
        if (picker.day == day && picker.month == month && picker.year == year) return
        updateState { copy(date = date.copy(picker = picker.withDate(day, month, year, picker.isLeapMonth))) }
        resolvePicker()
    }

    private fun toggleLeapMonth(isEnabled: Boolean) {
        val picker = state.value.date.picker
        if (!picker.canToggleLeapMonth || picker.isLeapMonth == isEnabled) return
        updateState { copy(date = date.copy(picker = picker.copy(isLeapMonth = isEnabled))) }
        resolvePicker()
    }

    private fun resolvePicker() {
        pickerJob?.cancel()
        pickerJob = viewModelScope.launch {
            state.value.date.picker.resolve(convertLunarToSolarUseCase, convertSolarToLunarUseCase)
                .onSuccess { resolved -> updateState { copy(date = date.copy(picker = resolved)) } }
                .onFailure { e -> log(tag).w(e) { "Resolve picked event date failed" } }
        }
    }

    private fun confirmDate() {
        val picker = state.value.date.picker
        if (picker.error != null) return
        val solar = picker.solarResult ?: return
        updateState { copy(hasChanges = true, date = date.copy(picker = picker.copy(isVisible = false))) }
        if (picker.mode == DatePickerModeValue.LUNAR) {
            showDate(true, picker.day, picker.month, picker.year, picker.isLeapMonth)
        } else {
            showDate(false, solar.day, solar.month.number, solar.year, false)
        }
    }

    private fun confirmSave() {
        val current = state.value
        if (current.isSaving || current.isLoading) return
        val date = current.date
        if (!date.hasDate) {
            updateState {
                copy(
                    fields = fields.copy(titleError = FieldErrorValue.REQUIRED.takeIf { fields.title.isBlank() }),
                    date = this.date.copy(dateError = FieldErrorValue.REQUIRED),
                )
            }
            return
        }
        val input = PersonalEventInput(
            id = args.eventId,
            title = current.fields.title,
            date = eventDateOf(date.isLunar, date.day, date.month, date.year, date.isLeapMonth),
            isYearly = current.fields.isYearly,
            reminder = EventReminder(
                daysBefore = current.reminder.daysBefore,
                time = LocalTime(current.reminder.minuteOfDay / 60, current.reminder.minuteOfDay % 60),
            ),
        )
        updateState { copy(isSaving = true) }
        viewModelScope.launchNonCancellable {
            savePersonalEventUseCase(input)
                .onSuccess { result ->
                    when (result) {
                        is PersonalEventSaveResult.Saved -> {
                            updateState { copy(hasChanges = false) }
                            sendEffect(EventFormEffect.Form.NavigateBack(EventFormEffect.Form.Message.SAVED))
                        }
                        is PersonalEventSaveResult.Invalid -> updateState {
                            copy(
                                isSaving = false,
                                fields = fields.copy(
                                    titleError = when {
                                        PersonalEventError.TITLE_MISSING in result.errors -> FieldErrorValue.REQUIRED
                                        PersonalEventError.TITLE_TOO_LONG in result.errors -> FieldErrorValue.TOO_LONG
                                        else -> null
                                    },
                                ),
                                date = this.date.copy(
                                    dateError = FieldErrorValue.DATE_NOT_EXISTING.takeIf { PersonalEventError.DATE_NOT_EXISTING in result.errors },
                                ),
                            )
                        }
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Save event failed" }
                    updateState { copy(isSaving = false) }
                    sendEffect(EventFormEffect.Form.ShowMessage(EventFormEffect.Form.Message.SAVE_FAILED))
                }
        }
    }

    private fun confirmDelete() {
        val eventId = args.eventId ?: return
        if (!state.value.showDeleteConfirm) return
        updateState { copy(showDeleteConfirm = false, hasChanges = false) }
        sendEffect(EventFormEffect.Form.RequestDelete(eventId))
    }

    companion object {
        const val FIRST_YEAR = 1900
        const val LAST_YEAR = 2100
        const val TITLE_MAX = 60
        const val MIN_DAYS_BEFORE = 1
        const val MAX_DAYS_BEFORE = 30
        const val NEXT_DATE_WINDOW_DAYS = 800
    }
}
