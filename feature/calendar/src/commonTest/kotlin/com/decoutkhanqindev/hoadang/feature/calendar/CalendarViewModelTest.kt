package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveDayAnniversariesUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.StubSubtitleUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.UpcomingStubKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.CalendarViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
    private class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
        override fun now(): Instant = start + scheduler.currentTime.milliseconds
    }

    private class Subject(
        val viewModel: CalendarViewModel,
        val analytics: FakeAnalytics,
        val deceased: FakeDeceasedRepository,
        val effects: List<CalendarEffect>,
    )

    private val baNoi = Deceased(
        id = 1,
        fullName = "Nguyễn Thị Lan",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = LunarDate(8, 11, 1998, false),
        photoPath = null,
        note = null,
        reminder = AnniversaryReminder(),
    )

    private val classReunion = PersonalEvent(
        id = 5,
        title = "Họp lớp",
        date = EventDate.Solar(LocalDate(2026, 12, 10)),
        isYearly = false,
        reminder = EventReminder(),
    )

    private fun calendarTest(
        start: String = "2026-12-08T06:30",
        deceasedList: List<Deceased> = listOf(baNoi),
        events: List<PersonalEvent> = emptyList(),
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val calendar = FakeCalendarRepository()
            val content = FakeContentRepository()
            val deceased = FakeDeceasedRepository(deceasedList)
            val personalEvents = FakePersonalEventRepository(events)
            val occasions = FakeOccasionRepository()
            val analytics = FakeAnalytics()
            val viewModel = CalendarViewModel(
                observeMonthGridUseCase = ObserveMonthGridUseCase(calendar, deceased, occasions, content),
                getCalendarDayUseCase = GetCalendarDayUseCase(calendar, content),
                observeDayItemsUseCase = ObserveDayItemsUseCase(deceased, personalEvents, occasions, content),
                observeDayAnniversariesUseCase = ObserveDayAnniversariesUseCase(deceased, content),
                observeUpcomingUseCase = ObserveUpcomingUseCase(deceased, personalEvents, occasions, content),
                observeAnniversariesUseCase = ObserveAnniversariesUseCase(deceased, content),
                portraitManager = FakePortraitManager(),
                analytics = analytics,
                clock = SchedulerClock(LocalDateTime.parse(start).toInstant(TimeZone.UTC), testScheduler),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<CalendarEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, analytics, deceased, effects))
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, intent: CalendarIntent) {
        subject.viewModel.onIntent(intent)
        runCurrent()
    }

    private val Subject.month get() = viewModel.state.value.month

    @Test
    fun `opening the tab shows this month with today selected`() = calendarTest { subject ->
        assertEquals(2026, subject.month.displayYear)
        assertEquals(12, subject.month.displayMonth)
        assertEquals(LocalDate(2026, 12, 8), subject.month.selectedDate)
        assertEquals(35, subject.month.grid?.cells?.size)
        assertEquals(LocalDate(2026, 12, 8), subject.month.grid?.cells?.get(subject.month.grid!!.selectedIndex)?.date)
    }

    @Test
    fun `F02-4 next month at the end of 2100 stays`() = calendarTest(start = "2100-12-08T06:30") { subject ->
        send(subject, CalendarIntent.Month.ShowNextMonth)

        assertEquals(2100, subject.month.displayYear)
        assertEquals(12, subject.month.displayMonth)
        assertEquals(false, subject.month.grid?.canGoNext)
    }

    @Test
    fun `F02-4 previous month at the start of 1900 stays`() = calendarTest(start = "1900-01-15T06:30") { subject ->
        send(subject, CalendarIntent.Month.ShowPreviousMonth)

        assertEquals(1900, subject.month.displayYear)
        assertEquals(1, subject.month.displayMonth)
        assertEquals(false, subject.month.grid?.canGoPrevious)
    }

    @Test
    fun `F02-4 next month from December 2026 selects 1 January 2027`() = calendarTest { subject ->
        send(subject, CalendarIntent.Month.ShowNextMonth)

        assertEquals(2027, subject.month.displayYear)
        assertEquals(1, subject.month.displayMonth)
        assertEquals(LocalDate(2027, 1, 1), subject.month.selectedDate)
        assertEquals(1, subject.month.grid?.month)
    }

    @Test
    fun `F02-5 a cell outside the month moves to that month and selects it`() = calendarTest { subject ->
        send(subject, CalendarIntent.Month.SelectDay(LocalDate(2027, 1, 1)))

        assertEquals(1, subject.month.displayMonth)
        assertEquals(LocalDate(2027, 1, 1), subject.month.selectedDate)
        assertEquals(LocalDate(2027, 1, 1), subject.month.selectedDay?.date)
    }

    @Test
    fun `today selected again goes back to this month`() = calendarTest { subject ->
        send(subject, CalendarIntent.Month.ShowNextMonth)
        send(subject, CalendarIntent.Month.ShowNextMonth)
        send(subject, CalendarIntent.Month.SelectToday)

        assertEquals(12, subject.month.displayMonth)
        assertEquals(LocalDate(2026, 12, 8), subject.month.selectedDate)
    }

    @Test
    fun `F02-6 a day without items shows the nearest anniversary`() = calendarTest { subject ->
        val nearest = subject.month.nearestItem

        assertTrue(subject.month.dayItems.isEmpty())
        assertEquals(UpcomingStubKindValue.ANNIVERSARY, nearest?.kind)
        assertEquals(1L, nearest?.targetId)
        assertEquals(8, nearest?.daysLeft)
        assertEquals(RelationValue.PATERNAL_GRANDMOTHER, nearest?.relation)
        assertEquals(AnniversaryKindValue.REGULAR, nearest?.anniversaryKind)
    }

    @Test
    fun `F02-6 a nearer event comes before the anniversary`() = calendarTest(events = listOf(classReunion)) { subject ->
        val nearest = subject.month.nearestItem

        assertEquals(UpcomingStubKindValue.EVENT, nearest?.kind)
        assertEquals(5L, nearest?.targetId)
        assertEquals(2, nearest?.daysLeft)
    }

    @Test
    fun `the anniversary day lists the memorial card of year 28`() = calendarTest { subject ->
        send(subject, CalendarIntent.Month.SelectDay(LocalDate(2026, 12, 16)))

        val card = (subject.month.dayItems.single() as DayItemUiModel.Memorial).card
        assertEquals(1L, card.deceasedId)
        assertEquals(28, card.yearNumber)
        assertEquals(8, card.daysLeft)
        assertEquals("8/11", card.lunarDayMonth)
        assertEquals("16/12", card.dayMonth)
    }

    @Test
    fun `F02-3 today with mung 1 tomorrow says tomorrow`() = calendarTest { subject ->
        assertEquals(StubSubtitleUiModel.Tomorrow("mùng 1 tháng 11"), subject.month.selectedDay?.subtitle)
    }

    @Test
    fun `F02-3 a later day counts the days left with the solar term`() = calendarTest { subject ->
        send(subject, CalendarIntent.Month.SelectDay(LocalDate(2026, 12, 16)))

        assertEquals(StubSubtitleUiModel.DaysFromToday(8, "Đại tuyết"), subject.month.selectedDay?.subtitle)
    }

    @Test
    fun `F02-3 an earlier day counts the days back`() = calendarTest { subject ->
        send(subject, CalendarIntent.Month.SelectDay(LocalDate(2026, 12, 1)))

        assertEquals(StubSubtitleUiModel.DaysFromToday(-7, "Tiểu tuyết"), subject.month.selectedDay?.subtitle)
    }

    @Test
    fun `F02-3 today with nothing tomorrow shows the solar term`() = calendarTest(start = "2026-12-10T06:30") { subject ->
        assertEquals(StubSubtitleUiModel.SolarTerm("Đại tuyết"), subject.month.selectedDay?.subtitle)
    }

    @Test
    fun `F02-7 midnight moves today and the days left`() = calendarTest(start = "2026-12-08T23:30") { subject ->
        advanceTimeBy(31.minutes)
        runCurrent()

        assertEquals(LocalDate(2026, 12, 9), subject.month.today)
        assertEquals(LocalDate(2026, 12, 9), subject.month.selectedDate)
        assertTrue(subject.month.grid?.cells?.single { it.date == LocalDate(2026, 12, 9) }?.isToday == true)
        assertEquals(7, subject.month.nearestItem?.daysLeft)
    }

    @Test
    fun `F02-19 opening the day detail sends one day view from the calendar`() = calendarTest { subject ->
        send(subject, CalendarIntent.Open.NavigateToDayDetail)

        assertEquals(listOf("day_view" to mapOf<String, Any?>("source" to "calendar", "offset_days" to 0)), subject.analytics.events)
        assertEquals(listOf<CalendarEffect>(CalendarEffect.Open.NavigateToDayDetail("2026-12-08")), subject.effects)
    }

    @Test
    fun `deleting the deceased removes the anniversary mark at once`() = calendarTest { subject ->
        assertTrue(subject.month.grid?.cells?.single { it.date == LocalDate(2026, 12, 16) }?.hasAnniversary == true)

        subject.deceased.all.value = emptyList()
        runCurrent()

        assertFalse(subject.month.grid?.cells?.single { it.date == LocalDate(2026, 12, 16) }?.hasAnniversary == true)
        assertTrue(subject.month.nearestItem == null)
    }

    @Test
    fun `F02-8 the picker confirms February 2027 and dismissing keeps the month`() = calendarTest { subject ->
        send(subject, CalendarIntent.Picker.ShowMonthYearPicker)
        assertTrue(subject.viewModel.state.value.picker.showMonthYearPicker)
        assertEquals(12, subject.viewModel.state.value.picker.month)
        assertEquals(2026, subject.viewModel.state.value.picker.year)

        send(subject, CalendarIntent.Picker.ChangePickerYear(2027))
        send(subject, CalendarIntent.Picker.ChangePickerMonth(2))
        assertEquals(listOf("Chạp", "Giêng"), subject.viewModel.state.value.picker.lunarMonths.map { it.shortName })
        send(subject, CalendarIntent.Picker.ConfirmMonthYear)

        assertFalse(subject.viewModel.state.value.picker.showMonthYearPicker)
        assertEquals(2, subject.month.displayMonth)
        assertEquals(28, subject.month.grid?.cells?.size)
        assertEquals(LocalDate(2027, 2, 1), subject.month.selectedDate)

        send(subject, CalendarIntent.Picker.ShowMonthYearPicker)
        send(subject, CalendarIntent.Picker.ChangePickerMonth(5))
        send(subject, CalendarIntent.Picker.DismissMonthYearPicker)

        assertFalse(subject.viewModel.state.value.picker.showMonthYearPicker)
        assertEquals(2, subject.month.displayMonth)
    }

    @Test
    fun `the picker goes back to this month`() = calendarTest { subject ->
        send(subject, CalendarIntent.Picker.ShowMonthYearPicker)
        send(subject, CalendarIntent.Picker.ChangePickerYear(2030))
        send(subject, CalendarIntent.Picker.SelectCurrentMonth)

        assertEquals(2026, subject.viewModel.state.value.picker.year)
        assertEquals(12, subject.viewModel.state.value.picker.month)
    }
}
