package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeleteDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeletePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObservePersonalEventsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestoreDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestorePersonalEventUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.DeletedItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.MemorialsViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsState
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
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MemorialsViewModelTest {
    private class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
        override fun now(): Instant = start + scheduler.currentTime.milliseconds
    }

    private class Subject(
        val viewModel: MemorialsViewModel,
        val deceased: FakeDeceasedRepository,
        val events: FakePersonalEventRepository,
        val portraits: FakePortraitManager,
        val scheduler: FakeReminderScheduler,
        val effects: List<MemorialsEffect>,
    )

    private fun deceased(id: Long, fullName: String, relation: Relation, deathDate: LunarDate, photoPath: String? = null) = Deceased(
        id = id,
        fullName = fullName,
        relation = relation,
        customRelation = null,
        deathDate = deathDate,
        photoPath = photoPath,
        note = null,
        reminder = AnniversaryReminder(),
    )

    private val baNoi = deceased(1, "Nguyễn Thị Lan", Relation.PATERNAL_GRANDMOTHER, LunarDate(8, 11, 1998, false), "portraits/1.jpg")
    private val ongNoi = deceased(2, "Nguyễn Văn Phúc", Relation.PATERNAL_GRANDFATHER, LunarDate(12, 1, 2012, false))
    private val ongNgoai = deceased(3, "Trần Văn Hải", Relation.MATERNAL_GRANDFATHER, LunarDate(25, 3, 2025, false))

    private val motherBirthday = PersonalEvent(
        id = 1,
        title = "Sinh nhật mẹ",
        date = EventDate.Lunar(LunarDate(20, 12, 2000, false)),
        isYearly = true,
        reminder = EventReminder(),
    )
    private val wedding = PersonalEvent(
        id = 2,
        title = "Kỷ niệm ngày cưới",
        date = EventDate.Solar(LocalDate(2010, 3, 18)),
        isYearly = true,
        reminder = EventReminder(),
    )
    private val pastReunion = PersonalEvent(
        id = 3,
        title = "Họp lớp",
        date = EventDate.Solar(LocalDate(2026, 11, 20)),
        isYearly = false,
        reminder = EventReminder(),
    )

    private fun memorialsTest(
        start: String = "2026-12-08T06:30",
        deceasedList: List<Deceased> = listOf(ongNgoai, baNoi, ongNoi),
        eventList: List<PersonalEvent> = listOf(pastReunion, wedding, motherBirthday),
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val content = FakeContentRepository()
            val deceased = FakeDeceasedRepository(deceasedList)
            val events = FakePersonalEventRepository(eventList)
            val occasions = FakeOccasionRepository()
            val portraits = FakePortraitManager()
            val scheduler = FakeReminderScheduler()
            val widgetUpdater = FakeWidgetUpdater()
            val viewModel = MemorialsViewModel(
                observeAnniversariesUseCase = ObserveAnniversariesUseCase(deceased, content),
                observePersonalEventsUseCase = ObservePersonalEventsUseCase(events),
                deleteDeceasedUseCase = DeleteDeceasedUseCase(deceased, occasions, portraits, scheduler, widgetUpdater),
                restoreDeceasedUseCase = RestoreDeceasedUseCase(deceased, occasions, portraits, scheduler, widgetUpdater),
                deletePersonalEventUseCase = DeletePersonalEventUseCase(events, scheduler, widgetUpdater),
                restorePersonalEventUseCase = RestorePersonalEventUseCase(events, scheduler, widgetUpdater),
                portraitManager = portraits,
                clock = SchedulerClock(LocalDateTime.parse(start).toInstant(TimeZone.UTC), testScheduler),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<MemorialsEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, deceased, events, portraits, scheduler, effects))
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, intent: MemorialsIntent) {
        subject.viewModel.onIntent(intent)
        runCurrent()
    }

    private val Subject.state: MemorialsState get() = viewModel.state.value

    private val Subject.lastUndoToken: Long
        get() = (effects.last() as MemorialsEffect.ShowMessage).undoToken

    @Test
    fun `F04-9 memorials come nearest first with their kind`() = memorialsTest { subject ->
        assertFalse(subject.state.isLoading)
        assertEquals(listOf(1L, 2L, 3L), subject.state.memorials.map { it.deceasedId })
        assertEquals(listOf(8, 71, 144), subject.state.memorials.map { it.daysLeft })
        assertEquals(listOf(28, 15), subject.state.memorials.take(2).map { it.yearNumber })
        assertEquals(AnniversaryKindValue.FINAL, subject.state.memorials.last().kind)
        assertEquals("8/11", subject.state.memorials.first().lunarDayMonth)
        assertEquals("16/12", subject.state.memorials.first().dayMonth)
    }

    @Test
    fun `F04-9 events come by next date and a past one-off event goes last`() = memorialsTest { subject ->
        val events = subject.state.events

        assertEquals(listOf("Sinh nhật mẹ", "Kỷ niệm ngày cưới", "Họp lớp"), events.map { it.title })
        assertTrue(events.first().isLunar)
        assertEquals("20 tháng Chạp", events.first().dateText)
        assertEquals(50, events.first().daysLeft)
        assertEquals(27, events.first().day)
        assertEquals(1, events.first().month)
        assertEquals("18/3", events[1].dateText)
        assertEquals(100, events[1].daysLeft)
        assertTrue(events.last().isPast)
    }

    @Test
    fun `F04-9 only events leaves the memorial list empty and keeps the events`() = memorialsTest(deceasedList = emptyList()) { subject ->
        assertTrue(subject.state.memorials.isEmpty())
        assertEquals(3, subject.state.events.size)
    }

    @Test
    fun `F04-9 no memorial and no event is the empty screen`() = memorialsTest(deceasedList = emptyList(), eventList = emptyList()) { subject ->
        assertFalse(subject.state.isLoading)
        assertTrue(subject.state.memorials.isEmpty())
        assertTrue(subject.state.events.isEmpty())
    }

    @Test
    fun `days left count down after midnight`() = memorialsTest(start = "2026-12-08T23:00") { subject ->
        advanceTimeBy(2.hours)
        runCurrent()

        assertEquals(7, subject.state.memorials.first().daysLeft)
    }

    @Test
    fun `F04-16 deleting a memorial shows an undo toast and undo brings it back`() = memorialsTest { subject ->
        send(subject, MemorialsIntent.DeleteMemorial(1))

        assertEquals(listOf(2L, 3L), subject.state.memorials.map { it.deceasedId })
        assertEquals(
            DeletedItemUiModel.Deceased(RelationValue.PATERNAL_GRANDMOTHER, null, "Nguyễn Thị Lan"),
            (subject.effects.last() as MemorialsEffect.ShowMessage).deleted,
        )

        send(subject, MemorialsIntent.UndoToastResult(subject.lastUndoToken, isUndone = true))

        assertEquals(listOf(1L, 2L, 3L), subject.state.memorials.map { it.deceasedId })
        assertEquals("portraits/1.jpg", subject.deceased.all.value.first { it.id == 1L }.photoPath)
        assertTrue(subject.portraits.deleted.isEmpty())
        assertEquals(2, subject.scheduler.count)
    }

    @Test
    fun `F04-8 an expired undo deletes the photo left in the trash`() = memorialsTest { subject ->
        send(subject, MemorialsIntent.DeleteMemorial(1))
        send(subject, MemorialsIntent.UndoToastResult(subject.lastUndoToken, isUndone = false))

        assertEquals(listOf("portraits/tmp/1.jpg"), subject.portraits.deleted)
        assertFalse(subject.state.memorials.any { it.deceasedId == 1L })
    }

    @Test
    fun `a newer delete expires the older toast and each undo keeps its own item`() = memorialsTest { subject ->
        send(subject, MemorialsIntent.DeleteMemorial(1))
        val first = subject.lastUndoToken
        send(subject, MemorialsIntent.DeleteMemorial(2))
        val second = subject.lastUndoToken

        send(subject, MemorialsIntent.UndoToastResult(first, isUndone = false))
        send(subject, MemorialsIntent.UndoToastResult(second, isUndone = true))
        send(subject, MemorialsIntent.UndoToastResult(second, isUndone = true))

        assertEquals(listOf(2L, 3L), subject.state.memorials.map { it.deceasedId })
        assertEquals(listOf("portraits/tmp/1.jpg"), subject.portraits.deleted)
    }

    @Test
    fun `deleting an event shows an undo toast and undo brings it back`() = memorialsTest { subject ->
        send(subject, MemorialsIntent.DeleteEvent(2))

        assertFalse(subject.state.events.any { it.eventId == 2L })
        assertEquals(DeletedItemUiModel.Event, (subject.effects.last() as MemorialsEffect.ShowMessage).deleted)

        send(subject, MemorialsIntent.UndoToastResult(subject.lastUndoToken, isUndone = true))

        assertTrue(subject.state.events.any { it.eventId == 2L })
    }

    @Test
    fun `choosing a kind in the add sheet closes it and opens the form`() = memorialsTest { subject ->
        send(subject, MemorialsIntent.ShowAddSheet)
        assertTrue(subject.state.showAddSheet)

        send(subject, MemorialsIntent.NavigateToEventForm())

        assertFalse(subject.state.showAddSheet)
        assertEquals(MemorialsEffect.NavigateToEventForm(null), subject.effects.last())
    }
}
