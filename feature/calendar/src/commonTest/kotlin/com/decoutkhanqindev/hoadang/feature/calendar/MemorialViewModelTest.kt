package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetAnniversaryPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveMemorialUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.AddCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveCustomOfferingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.RemoveCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.eveningDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.remindDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.MemorialViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialState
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
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MemorialViewModelTest {
    private class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
        override fun now(): Instant = start + scheduler.currentTime.milliseconds
    }

    private class Subject(
        val viewModel: MemorialViewModel,
        val deceased: FakeDeceasedRepository,
        val scheduler: FakeReminderScheduler,
        val effects: List<MemorialEffect>,
        val occasions: FakeOccasionRepository,
    )

    private fun deceased(id: Long, deathDate: LunarDate) = Deceased(
        id = id,
        fullName = "Nguyễn Thị Lan",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = deathDate,
        photoPath = null,
        note = "Bà thích hoa cúc vàng.",
        reminder = AnniversaryReminder(),
    )

    private val baNoi = deceased(1, LunarDate(8, 11, 1998, false))
    private val firstYear = deceased(2, LunarDate(8, 11, 2025, false))

    private fun prayer(id: String) = Prayer(
        id = id,
        code = id,
        title = id,
        categoryId = "gio",
        minutes = 3,
        whenToUse = "",
        offerings = listOf(OfferingItem("Hương, hoa, đèn nến", null), OfferingItem("Mâm cơm cúng", null)),
        body = emptyList(),
        source = "",
        reviewedBy = "",
        reviewedAt = LocalDate(2026, 1, 1),
    )

    private fun memorialTest(
        deceasedId: Long = 1,
        start: String = "2026-12-08T06:30",
        deceasedList: List<Deceased> = listOf(baNoi, firstYear),
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val content = FakeContentRepository(
                prayerIds = mapOf(
                    AnniversaryKind.FIRST to "van_khan_gio_dau",
                    AnniversaryKind.FINAL to "van_khan_gio_het",
                    AnniversaryKind.REGULAR to "van_khan_gio_thuong",
                ),
            )
            val deceased = FakeDeceasedRepository(deceasedList)
            val occasions = FakeOccasionRepository()
            val prayers = FakePrayerRepository(listOf(prayer("van_khan_gio_dau"), prayer("van_khan_gio_thuong")))
            val scheduler = FakeReminderScheduler()
            val widgetUpdater = FakeWidgetUpdater()
            val viewModel = MemorialViewModel(
                deceasedId = deceasedId,
                observeMemorialUseCase = ObserveMemorialUseCase(deceased, content),
                getAnniversaryPrayerUseCase = GetAnniversaryPrayerUseCase(content, prayers),
                observeOfferingChecklistUseCase = ObserveOfferingChecklistUseCase(occasions),
                toggleOfferingItemUseCase = ToggleOfferingItemUseCase(occasions),
                observeCustomOfferingsUseCase = ObserveCustomOfferingsUseCase(occasions),
                addCustomOfferingUseCase = AddCustomOfferingUseCase(occasions),
                removeCustomOfferingUseCase = RemoveCustomOfferingUseCase(occasions),
                saveDeceasedUseCase = SaveDeceasedUseCase(deceased, scheduler, widgetUpdater),
                portraitManager = FakePortraitManager(),
                clock = SchedulerClock(LocalDateTime.parse(start).toInstant(TimeZone.UTC), testScheduler),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<MemorialEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, deceased, scheduler, effects, occasions))
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, intent: MemorialIntent) {
        subject.viewModel.onIntent(intent)
        runCurrent()
    }

    private val Subject.state: MemorialState get() = viewModel.state.value

    @Test
    fun `F04-10 the page shows the next anniversary and the prayer of its kind`() = memorialTest { subject ->
        val header = subject.state.page.header!!

        assertFalse(subject.state.isLoading)
        assertEquals("8 tháng 11 năm Mậu Dần", header.deathLunarFull)
        assertEquals(1998, header.deathSolarYear)
        assertEquals("8 tháng 11", header.nextLunarText)
        assertEquals("Thứ Tư, 16/12/2026", header.nextDateText)
        assertEquals(8, header.daysLeft)
        assertEquals(28, header.yearNumber)
        assertEquals("9:00", header.reminderTime)
        assertEquals("van_khan_gio_thuong", subject.state.page.prayerId)
        assertEquals(listOf("Hương, hoa, đèn nến", "Mâm cơm cúng"), subject.state.page.offerings.map { it.text })
        assertEquals("Bà thích hoa cúc vàng.", subject.state.page.note)
    }

    @Test
    fun `F04-10 the first anniversary opens the prayer for the first anniversary`() = memorialTest(deceasedId = 2) { subject ->
        assertEquals("van_khan_gio_dau", subject.state.page.prayerId)
    }

    @Test
    fun `F04-10 a kind without a prayer has no prayer and no listed offerings`() = memorialTest(deceasedId = 2, start = "2027-11-01T06:30") { subject ->
        assertNull(subject.state.page.prayerId)
        assertTrue(subject.state.page.offerings.isEmpty())
    }

    @Test
    fun `F04-10 offerings checked for this anniversary are cleared for the next one`() = memorialTest { subject ->
        send(subject, MemorialIntent.Offering.ToggleOffering(0))
        assertEquals(listOf(true, false), subject.state.page.offerings.map { it.isChecked })

        advanceTimeBy(9.days)
        runCurrent()

        assertEquals("Chủ Nhật, 5/12/2027", subject.state.page.header?.nextDateText)
        assertEquals(listOf(false, false), subject.state.page.offerings.map { it.isChecked })
    }

    @Test
    fun `F04-10 on the anniversary day the seal counts zero days`() = memorialTest(start = "2026-12-16T06:30") { subject ->
        assertEquals(0, subject.state.page.header?.daysLeft)
    }

    @Test
    fun `F04-10 a deceased removed elsewhere closes the page`() = memorialTest(deceasedId = 9) { subject ->
        assertEquals(MemorialEffect.Page.NavigateBack(isMissing = true), subject.effects.last())
    }

    @Test
    fun `the prayer opens with the date of the next anniversary and the deceased`() = memorialTest { subject ->
        send(subject, MemorialIntent.Page.NavigateToPrayer)

        assertEquals(MemorialEffect.Page.NavigateToPrayer("van_khan_gio_thuong", "2026-12-16", 1), subject.effects.last())
    }

    @Test
    fun `F04-6 changing the reminder saves at once and shows a message`() = memorialTest { subject ->
        send(subject, MemorialIntent.Reminder.ShowReminderSheet)
        assertTrue(subject.state.reminder.isVisible)
        assertEquals(LocalDate(2026, 12, 16), subject.state.reminder.nextDate)

        send(subject, MemorialIntent.Reminder.ChangeReminderDays(3))
        send(subject, MemorialIntent.Reminder.ChangeReminderTime(8 * 60 + 30))
        send(subject, MemorialIntent.Reminder.ToggleEveningReminder(isEnabled = false))
        send(subject, MemorialIntent.Reminder.ConfirmReminder)

        val saved = subject.deceased.all.value.first { it.id == 1L }.reminder
        assertFalse(subject.state.reminder.isVisible)
        assertEquals(AnniversaryReminder(daysBefore = 3, time = LocalTime(8, 30), isEveningBeforeEnabled = false), saved)
        assertEquals(1, subject.scheduler.count)
        assertEquals(MemorialEffect.Reminder.ShowMessage, subject.effects.last())
        assertEquals(3, subject.state.page.header?.reminderDays)
    }

    @Test
    fun `F04-6 reminder days stay between 1 and 30`() = memorialTest { subject ->
        send(subject, MemorialIntent.Reminder.ShowReminderSheet)

        send(subject, MemorialIntent.Reminder.ChangeReminderDays(0))
        assertEquals(1, subject.state.reminder.daysBefore)

        send(subject, MemorialIntent.Reminder.ChangeReminderDays(31))
        assertEquals(30, subject.state.reminder.daysBefore)
    }

    @Test
    fun `an unchanged reminder closes the sheet without saving`() = memorialTest { subject ->
        send(subject, MemorialIntent.Reminder.ShowReminderSheet)
        send(subject, MemorialIntent.Reminder.ConfirmReminder)

        assertFalse(subject.state.reminder.isVisible)
        assertEquals(0, subject.scheduler.count)
        assertTrue(subject.effects.none { it is MemorialEffect.Reminder })
    }

    @Test
    fun `confirming the delete asks the list to delete`() = memorialTest { subject ->
        send(subject, MemorialIntent.Delete.ShowDeleteConfirm)
        assertTrue(subject.state.delete.showDeleteConfirm)

        send(subject, MemorialIntent.Delete.ConfirmDelete)

        assertFalse(subject.state.delete.showDeleteConfirm)
        assertEquals(MemorialEffect.Delete.RequestDelete(1), subject.effects.last())
        assertEquals(2, subject.deceased.all.value.size)
    }

    @Test
    fun `deleting from the page does not report the page as missing`() = memorialTest { subject ->
        send(subject, MemorialIntent.Delete.ShowDeleteConfirm)
        send(subject, MemorialIntent.Delete.ConfirmDelete)
        subject.deceased.all.value = subject.deceased.all.value.filterNot { it.id == 1L }
        runCurrent()

        assertTrue(subject.effects.none { it is MemorialEffect.Page.NavigateBack })
    }

    @Test
    fun `a second confirm after the sheet closed does not ask to delete again`() = memorialTest { subject ->
        send(subject, MemorialIntent.Delete.ShowDeleteConfirm)
        send(subject, MemorialIntent.Delete.ConfirmDelete)
        send(subject, MemorialIntent.Delete.ConfirmDelete)

        assertEquals(1, subject.effects.count { it is MemorialEffect.Delete.RequestDelete })
    }

    @Test
    fun `a reminder day already past is left out of the sheet`() = memorialTest(start = "2026-12-14T06:30") { subject ->
        send(subject, MemorialIntent.Reminder.ShowReminderSheet)

        assertNull(subject.state.reminder.remindDate)
        assertEquals(LocalDate(2026, 12, 15), subject.state.reminder.eveningDate)
    }

    @Test
    fun `a custom offering joins the list for every anniversary while marks reset`() = memorialTest { subject ->
        send(subject, MemorialIntent.Offering.ShowAddOffering)
        send(subject, MemorialIntent.Offering.ChangeOfferingName(" Xôi gấc "))
        send(subject, MemorialIntent.Offering.ConfirmAddOffering)

        assertFalse(subject.state.offering.showAddOffering)
        val added = subject.state.page.offerings.last()
        assertEquals("Xôi gấc", added.text)
        assertNotNull(added.customId)
        send(subject, MemorialIntent.Offering.ToggleOffering(added.index))
        assertTrue(subject.state.page.offerings.last().isChecked)

        advanceTimeBy(9.days)
        runCurrent()

        assertEquals("Xôi gấc", subject.state.page.offerings.last().text)
        assertFalse(subject.state.page.offerings.last().isChecked)
    }

    @Test
    fun `removing a custom offering asks first then drops it and its mark`() = memorialTest { subject ->
        send(subject, MemorialIntent.Offering.ChangeOfferingName("Xôi gấc"))
        send(subject, MemorialIntent.Offering.ConfirmAddOffering)
        val added = subject.state.page.offerings.last()
        val customId = assertNotNull(added.customId)
        send(subject, MemorialIntent.Offering.ToggleOffering(added.index))

        send(subject, MemorialIntent.Offering.ShowRemoveOffering(customId))
        assertTrue(subject.state.offering.showRemoveOffering)
        send(subject, MemorialIntent.Offering.ConfirmRemoveOffering)

        assertFalse(subject.state.offering.showRemoveOffering)
        assertEquals(2, subject.state.page.offerings.size)
        assertTrue(subject.occasions.checks.value.none { it.itemIndex == added.index })
    }

    @Test
    fun `a kind without a prayer still takes custom offerings`() = memorialTest(deceasedId = 2, start = "2027-11-01T06:30") { subject ->
        send(subject, MemorialIntent.Offering.ChangeOfferingName("Hoa cúc vàng"))
        send(subject, MemorialIntent.Offering.ConfirmAddOffering)

        assertEquals(listOf("Hoa cúc vàng"), subject.state.page.offerings.map { it.text })
    }
}
