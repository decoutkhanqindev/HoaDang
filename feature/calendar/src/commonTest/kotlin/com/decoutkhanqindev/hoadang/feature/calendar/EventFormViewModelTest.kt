package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetPersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SavePersonalEventUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.eventform.EventFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.EventFormViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class EventFormViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private class Subject(
        val viewModel: EventFormViewModel,
        val events: FakePersonalEventRepository,
        val effects: List<EventFormEffect>,
    )

    private val motherBirthday = PersonalEvent(
        id = 5,
        title = "Sinh nhật mẹ",
        date = EventDate.Lunar(LunarDate(20, 12, 2026, false)),
        isYearly = true,
        reminder = EventReminder(daysBefore = 2),
    )

    private fun eventTest(
        args: EventFormArgs = EventFormArgs(),
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val calendar = FakeCalendarRepository()
            val events = FakePersonalEventRepository(listOf(motherBirthday))
            val viewModel = EventFormViewModel(
                args = args,
                getPersonalEventUseCase = GetPersonalEventUseCase(events),
                savePersonalEventUseCase = SavePersonalEventUseCase(events, FakeReminderScheduler(), FakeWidgetUpdater()),
                convertLunarToSolarUseCase = ConvertLunarToSolarUseCase(calendar),
                convertSolarToLunarUseCase = ConvertSolarToLunarUseCase(calendar),
                clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<EventFormEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, events, effects))
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, vararg intents: EventFormIntent) {
        intents.forEach { subject.viewModel.onIntent(it) }
        runCurrent()
    }

    private val Subject.state: EventFormState get() = viewModel.state.value

    private fun TestScope.pickLunarDay(subject: Subject, day: Int, month: Int) {
        send(subject, EventFormIntent.Date.ShowDatePicker)
        send(subject, EventFormIntent.Date.ChangePickerDate(day, month, subject.state.date.picker.year))
        send(subject, EventFormIntent.Date.ConfirmDate)
    }

    @Test
    fun `F04-11 a yearly lunar event needs no year and shows its next date`() = eventTest { subject ->
        send(subject, EventFormIntent.Date.ShowDatePicker)
        assertFalse(subject.state.date.picker.hasYear)

        send(subject, EventFormIntent.Date.ChangePickerDate(20, 12, subject.state.date.picker.year), EventFormIntent.Date.ConfirmDate)

        assertEquals("20 tháng Chạp", subject.state.date.dateText)
        assertEquals("Thứ Tư 27/1/2027", subject.state.date.nextText)
        assertTrue(subject.state.hasChanges)
    }

    @Test
    fun `F04-11 a one-off event asks for the year`() = eventTest { subject ->
        send(subject, EventFormIntent.Field.ToggleYearly(isEnabled = false), EventFormIntent.Date.ShowDatePicker)

        assertTrue(subject.state.date.picker.hasYear)
    }

    @Test
    fun `F04-11 switching to the solar calendar keeps the same real day`() = eventTest { subject ->
        pickLunarDay(subject, 20, 12)

        send(subject, EventFormIntent.Date.SelectCalendarType(isLunar = false))

        assertFalse(subject.state.date.isLunar)
        assertEquals("27/1", subject.state.date.dateText)
        assertEquals(LocalDate(2027, 1, 27), subject.state.date.nextDate)
    }

    @Test
    fun `F04-11 an empty title or date is marked and nothing is saved`() = eventTest { subject ->
        send(subject, EventFormIntent.Form.ConfirmSave)

        assertEquals(FieldErrorValue.REQUIRED, subject.state.fields.titleError)
        assertEquals(FieldErrorValue.REQUIRED, subject.state.date.dateError)

        pickLunarDay(subject, 20, 12)
        send(subject, EventFormIntent.Form.ConfirmSave)

        assertEquals(FieldErrorValue.REQUIRED, subject.state.fields.titleError)
        assertEquals(1, subject.events.all.value.size)
        assertTrue(subject.effects.isEmpty())
    }

    @Test
    fun `saving a new event writes it and goes back with a message`() = eventTest { subject ->
        pickLunarDay(subject, 15, 1)
        send(subject, EventFormIntent.Field.ChangeTitle("Giỗ tổ họ"), EventFormIntent.Form.ConfirmSave)

        val saved = subject.events.all.value.last()
        assertEquals("Giỗ tổ họ", saved.title)
        assertEquals(EventDate.Lunar(LunarDate(15, 1, 2026, false)), saved.date)
        assertEquals(1, saved.reminder.daysBefore)
        assertEquals(EventFormEffect.Form.NavigateBack(EventFormEffect.Form.Message.SAVED), subject.effects.last())
    }

    @Test
    fun `a date from the converter opens on the solar calendar`() = eventTest(args = EventFormArgs(prefill = LocalDate(2027, 1, 27))) { subject ->
        assertFalse(subject.state.date.isLunar)
        assertEquals("27/1", subject.state.date.dateText)
        assertFalse(subject.state.hasChanges)
    }

    @Test
    fun `editing loads the event and deleting asks the list to delete`() = eventTest(args = EventFormArgs(eventId = 5)) { subject ->
        assertEquals("Sinh nhật mẹ", subject.state.fields.title)
        assertEquals("20 tháng Chạp", subject.state.date.dateText)
        assertEquals(2, subject.state.reminder.daysBefore)

        send(subject, EventFormIntent.Form.ShowDeleteConfirm, EventFormIntent.Form.ConfirmDelete, EventFormIntent.Form.ConfirmDelete)

        assertEquals(listOf(EventFormEffect.Form.RequestDelete(5)), subject.effects)
    }

    @Test
    fun `F04-6 the event reminder has no evening line and stays in range`() = eventTest { subject ->
        send(subject, EventFormIntent.Reminder.ShowReminderSheet, EventFormIntent.Reminder.ChangeReminderDays(40))

        assertNull(subject.state.reminderSheet.isEveningEnabled)
        assertEquals(30, subject.state.reminderSheet.daysBefore)
    }
}
