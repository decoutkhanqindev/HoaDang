package com.decoutkhanqindev.hoadang.feature.occasion

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByIdsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.FestivalViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalIntent
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_enable_notification
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_reminder_needs_permission
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_reminders_enabled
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
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class FestivalViewModelTest {
    private class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
        override fun now(): Instant = start + scheduler.currentTime.milliseconds
    }

    private class Subject(
        val viewModel: FestivalViewModel,
        val occasions: FakeOccasionRepository,
        val reminders: FakeReminderSettingsRepository,
        val scheduler: FakeReminderScheduler,
        val analytics: FakeAnalytics,
        val effects: List<FestivalEffect>,
    )

    private fun festivalTest(
        start: String = "2026-12-08T08:00",
        permission: PermissionStatus = PermissionStatus.GRANTED,
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val occasions = FakeOccasionRepository()
            val reminders = FakeReminderSettingsRepository()
            val scheduler = FakeReminderScheduler()
            val analytics = FakeAnalytics()
            val viewModel = FestivalViewModel(
                occasionId = "tet_ong_tao",
                observeOccasionsUseCase = ObserveOccasionsUseCase(occasions, FakeContentRepository()),
                observeOfferingChecklistUseCase = ObserveOfferingChecklistUseCase(occasions),
                toggleOfferingItemUseCase = ToggleOfferingItemUseCase(occasions),
                getPrayersByIdsUseCase = GetPrayersByIdsUseCase(FakePrayerRepository(samplePrayers())),
                observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminders),
                toggleOccasionReminderUseCase = ToggleOccasionReminderUseCase(reminders, scheduler),
                permissionManager = FakePermissionManager(permission),
                analytics = analytics,
                clock = SchedulerClock(LocalDateTime.parse(start).toInstant(TimeZone.UTC), testScheduler),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<FestivalEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, occasions, reminders, scheduler, analytics, effects))
            } finally {
                viewModel.viewModelScope.cancel()
                runCurrent()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, intent: FestivalIntent) {
        subject.viewModel.onIntent(intent)
        runCurrent()
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `the page shows the next kitchen gods day with its five offerings and prayer`() = festivalTest { subject ->
        assertEquals(LocalDate(2027, 1, 30), subject.state.header?.instanceDate)
        assertEquals(53, subject.state.header?.daysLeft)
        assertEquals(5, subject.state.offerings.size)
        assertTrue(subject.state.hasVegetarianOption)
        assertEquals(listOf("p_ong_tao"), subject.state.prayers.map { it.prayerId })
    }

    @Test
    fun `F06-3 two marked offerings stay until the day passes then the next year starts empty`() = festivalTest { subject ->
        send(subject, FestivalIntent.ToggleOffering(0))
        send(subject, FestivalIntent.ToggleOffering(2))
        assertEquals(2, subject.state.offerings.count { it.isChecked })

        advanceTimeBy(54.days)
        runCurrent()

        assertEquals(LocalDate(2028, 1, 19), subject.state.header?.instanceDate)
        assertEquals(0, subject.state.offerings.count { it.isChecked })
    }

    @Test
    fun `F06-3 the vegetarian tray has its own list and key`() = festivalTest { subject ->
        send(subject, FestivalIntent.ToggleOffering(0))
        send(subject, FestivalIntent.SelectOfferingVariant(isVegetarian = true))

        assertTrue(subject.state.isVegetarian)
        assertEquals(0, subject.state.offerings.count { it.isChecked })
        send(subject, FestivalIntent.ToggleOffering(1))
        assertEquals(
            setOf(1),
            subject.occasions.checks.value["tet_ong_tao:chay" to LocalDate(2027, 1, 30)],
        )
        assertEquals(setOf(0), subject.occasions.checks.value["tet_ong_tao" to LocalDate(2027, 1, 30)])
    }

    @Test
    fun `F06-4 turning the reminder off with permission saves it and plans again`() = festivalTest { subject ->
        assertTrue(subject.state.isReminderEnabled)

        send(subject, FestivalIntent.ToggleReminder(isEnabled = false))

        assertFalse(subject.state.isReminderEnabled)
        assertEquals(false, subject.reminders.reminderSettings().occasionEnabled["tet_ong_tao"])
        assertEquals(1, subject.scheduler.rescheduleCount)
        assertTrue(subject.effects.isEmpty())
    }

    @Test
    fun `F06-4 turning the reminder on without permission asks with an enable action`() =
        festivalTest(permission = PermissionStatus.DENIED) { subject ->
            send(subject, FestivalIntent.ToggleReminder(isEnabled = false))
            send(subject, FestivalIntent.ToggleReminder(isEnabled = true))

            assertTrue(subject.state.isReminderEnabled)
            assertEquals(
                FestivalEffect.ShowMessage(Res.string.occasion_reminder_needs_permission, Res.string.occasion_enable_notification),
                subject.effects.last(),
            )

            send(subject, FestivalIntent.EnableNotifications)
            assertEquals(FestivalEffect.RequestNotificationPermission, subject.effects.last())

            send(subject, FestivalIntent.NotificationPermissionResult(isGranted = true))
            assertEquals(FestivalEffect.ShowMessage(Res.string.occasion_reminders_enabled), subject.effects.last())
            assertEquals(3, subject.scheduler.rescheduleCount)
        }

    @Test
    fun `F06-5 sharing the vegetarian tray sends its name date and items`() = festivalTest { subject ->
        send(subject, FestivalIntent.SelectOfferingVariant(isVegetarian = true))
        send(subject, FestivalIntent.ShareFestival)

        val effect = subject.effects.single() as FestivalEffect.ShareFestival
        assertEquals("Tết ông Công ông Táo", effect.name)
        assertEquals(subject.state.header?.weekdayName, effect.weekdayName)
        assertEquals(subject.state.offerings.map { it.text }, effect.items)
        assertEquals(5, effect.items.size)
    }

    @Test
    fun `F06-8 opening the page sends one occasion view`() = festivalTest { subject ->
        send(subject, FestivalIntent.ToggleOffering(0))
        send(subject, FestivalIntent.ToggleReminder(isEnabled = false))

        assertEquals(
            listOf("occasion_view" to mapOf<String, Any?>("occasion_id" to "tet_ong_tao", "days_to_occasion" to 53)),
            subject.analytics.events,
        )
    }

    @Test
    fun `opening a prayer passes the day of the occasion`() = festivalTest { subject ->
        send(subject, FestivalIntent.NavigateToPrayer("p_ong_tao"))

        assertEquals(FestivalEffect.NavigateToPrayer("p_ong_tao", "2027-01-30"), subject.effects.single())
    }
}
