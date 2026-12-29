package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.GetReminderOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.notification.NotificationSheetValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsIntent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NotificationSettingsViewModelTest {
    private class Subject(
        val viewModel: NotificationSettingsViewModel,
        val reminders: FakeReminderSettingsRepository,
        val mindfulness: FakeMindfulnessSettingsRepository,
        val reminderScheduler: FakeReminderScheduler,
        val bellScheduler: FakeBellScheduler,
        val permission: FakePermissionManager,
        val analytics: FakeAnalytics,
        val effects: List<NotificationSettingsEffect>,
    )

    private fun notificationTest(
        reminder: ReminderSettings = defaultReminderSettings(isMoonDaysEnabled = true, isOccasionsEnabled = true),
        isBellEnabled: Boolean = false,
        permission: PermissionStatus = PermissionStatus.GRANTED,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val reminders = FakeReminderSettingsRepository(reminder)
        val mindfulness = FakeMindfulnessSettingsRepository(isBellEnabled)
        val reminderScheduler = FakeReminderScheduler()
        val bellScheduler = FakeBellScheduler()
        val permissionManager = FakePermissionManager(permission)
        val analytics = FakeAnalytics()
        viewModelTest(
            create = {
                NotificationSettingsViewModel(
                    observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminders),
                    saveReminderSettingsUseCase = SaveReminderSettingsUseCase(reminders, reminderScheduler),
                    observeMindfulnessSettingsUseCase = ObserveMindfulnessSettingsUseCase(mindfulness),
                    saveMindfulnessSettingsUseCase = SaveMindfulnessSettingsUseCase(mindfulness, bellScheduler),
                    getReminderOccasionsUseCase = GetReminderOccasionsUseCase(FakeOccasionRepository(occasions())),
                    permissionManager = permissionManager,
                    analytics = analytics,
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, reminders, mindfulness, reminderScheduler, bellScheduler, permissionManager, analytics, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `saved settings and enabled occasions fill the screen`() = notificationTest(
        reminder = defaultReminderSettings(isMoonDaysEnabled = true, isOccasionsEnabled = true)
            .copy(occasionEnabled = mapOf("tet" to false, "doan_ngo" to true)),
    ) { subject ->
        assertTrue(subject.state.isMoonDaysEnabled)
        assertEquals(LocalTime(18, 0), subject.state.moonDayTime)
        assertEquals(2, subject.state.enabledOccasionCount)
        assertEquals(listOf(7, 1), subject.state.occasionDaysBefore)
        assertFalse(subject.state.isNotificationOff)
    }

    @Test
    fun `F12-4 turning moon day reminders off saves and replans`() = notificationTest { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMoonDays(false))
        runCurrent()

        assertFalse(subject.reminders.state.value.isMoonDaysEnabled)
        assertEquals(1, subject.reminderScheduler.rescheduleCount)
    }

    @Test
    fun `F12-4 changing the evening time to 19 00 saves it`() = notificationTest { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ShowTimeSheet(NotificationSheetValue.MOON_DAY_TIME))
        subject.viewModel.onIntent(NotificationSettingsIntent.ChangeDraftStartTime(19 * 60))
        subject.viewModel.onIntent(NotificationSettingsIntent.ConfirmTimeSheet)
        runCurrent()

        assertEquals(LocalTime(19, 0), subject.reminders.state.value.moonDayTime)
        assertNull(subject.state.sheet)
        assertEquals(1, subject.reminderScheduler.rescheduleCount)
    }

    @Test
    fun `F12-4 adding the 6 00 morning reminder saves it`() = notificationTest { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMoonDayMorning(true))
        runCurrent()

        assertTrue(subject.reminders.state.value.isMoonDayMorningEnabled)
    }

    @Test
    fun `the morning switch is ignored while moon day reminders are off`() = notificationTest(
        reminder = defaultReminderSettings(isMoonDaysEnabled = false),
    ) { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMoonDayMorning(true))
        subject.viewModel.onIntent(NotificationSettingsIntent.ShowTimeSheet(NotificationSheetValue.MOON_DAY_TIME))
        runCurrent()

        assertFalse(subject.reminders.state.value.isMoonDayMorningEnabled)
        assertNull(subject.state.sheet)
        assertEquals(0, subject.reminderScheduler.rescheduleCount)
    }

    @Test
    fun `turning anniversaries off saves it`() = notificationTest(
        reminder = defaultReminderSettings(isAnniversariesEnabled = true),
    ) { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleAnniversaries(false))
        runCurrent()

        assertFalse(subject.reminders.state.value.isAnniversariesEnabled)
    }

    @Test
    fun `the permission card asks again or opens settings`() = notificationTest(permission = PermissionStatus.DENIED) { subject ->
        assertTrue(subject.state.isNotificationOff)
        subject.viewModel.onIntent(NotificationSettingsIntent.EnableNotifications)
        runCurrent()
        subject.permission.notification.value = PermissionStatus.BLOCKED
        subject.viewModel.onIntent(NotificationSettingsIntent.EnableNotifications)
        runCurrent()

        assertEquals(
            listOf(NotificationSettingsEffect.RequestNotificationPermission, NotificationSettingsEffect.OpenNotificationSettings),
            subject.effects,
        )
    }

    @Test
    fun `the bell turns on at once when notifications are allowed`() = notificationTest { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMindfulness(true))
        runCurrent()

        assertTrue(subject.mindfulness.state.value.isEnabled)
        assertEquals(1, subject.bellScheduler.rescheduleCount)
    }

    @Test
    fun `the bell asks for permission first and turns on once granted`() = notificationTest(
        permission = PermissionStatus.DENIED,
    ) { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMindfulness(true))
        runCurrent()
        assertFalse(subject.mindfulness.state.value.isEnabled)

        subject.viewModel.onIntent(NotificationSettingsIntent.NotificationPermissionResult(isGranted = true))
        runCurrent()

        assertEquals(listOf<NotificationSettingsEffect>(NotificationSettingsEffect.RequestNotificationPermission), subject.effects)
        assertTrue(subject.mindfulness.state.value.isEnabled)
    }

    @Test
    fun `a blocked permission explains why the bell cannot turn on`() = notificationTest(
        permission = PermissionStatus.BLOCKED,
    ) { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMindfulness(true))
        runCurrent()

        assertFalse(subject.mindfulness.state.value.isEnabled)
        assertTrue(subject.effects.single() is NotificationSettingsEffect.ShowMessage)
    }

    @Test
    fun `confirming the window saves start and end`() = notificationTest(isBellEnabled = true) { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.ShowTimeSheet(NotificationSheetValue.WINDOW))
        assertEquals(7 * 60, subject.state.draftStartMinuteOfDay)
        assertEquals(21 * 60, subject.state.draftEndMinuteOfDay)
        subject.viewModel.onIntent(NotificationSettingsIntent.ChangeDraftStartTime(6 * 60 + 30))
        subject.viewModel.onIntent(NotificationSettingsIntent.ChangeDraftEndTime(22 * 60))
        subject.viewModel.onIntent(NotificationSettingsIntent.ConfirmTimeSheet)
        runCurrent()

        assertEquals(LocalTime(6, 30), subject.mindfulness.state.value.windowStart)
        assertEquals(LocalTime(22, 0), subject.mindfulness.state.value.windowEnd)
        assertEquals(1, subject.bellScheduler.rescheduleCount)
    }

    @Test
    fun `each link opens its screen`() = notificationTest { subject ->
        subject.viewModel.onIntent(NotificationSettingsIntent.NavigateToFestivalReminders)
        subject.viewModel.onIntent(NotificationSettingsIntent.NavigateToMindfulnessBell)
        subject.viewModel.onIntent(NotificationSettingsIntent.NavigateBack)
        runCurrent()

        assertEquals(
            listOf(
                NotificationSettingsEffect.NavigateToFestivalReminders,
                NotificationSettingsEffect.NavigateToMindfulnessBell,
                NotificationSettingsEffect.NavigateBack,
            ),
            subject.effects,
        )
    }

    private fun occasions(): List<Occasion> = listOf(
        occasion("mung1", OccasionDateRule.LunarMonthly(1), isReminderDefault = true),
        occasion("tet", OccasionDateRule.LunarYearly(1, 1), isReminderDefault = true),
        occasion("doan_ngo", OccasionDateRule.LunarYearly(5, 5), isReminderDefault = false),
        occasion("vu_lan", OccasionDateRule.LunarYearly(7, 15), isReminderDefault = true),
    )

    private fun occasion(id: String, rule: OccasionDateRule, isReminderDefault: Boolean) = Occasion(
        id = id,
        name = id,
        category = "yearly",
        rule = rule,
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = isReminderDefault,
    )

    @Test
    fun `save reminder error reverts to previous value and shows message`() = notificationTest { subject ->
        subject.reminders.saveShouldFail = true
        runCurrent()

        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMoonDays(false))
        runCurrent()

        assertTrue(subject.reminders.state.value.isMoonDaysEnabled)
        assertTrue(subject.state.isMoonDaysEnabled)
        assertIs<NotificationSettingsEffect.ShowMessage>(subject.effects.last())
    }

    @Test
    fun `save mindfulness error reverts to previous value and shows message`() = notificationTest(isBellEnabled = true) { subject ->
        subject.mindfulness.saveShouldFail = true
        runCurrent()

        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMindfulness(false))
        runCurrent()

        assertTrue(subject.mindfulness.state.value.isEnabled)
        assertTrue(subject.state.isBellEnabled)
        assertIs<NotificationSettingsEffect.ShowMessage>(subject.effects.last())
    }

    @Test
    fun `turning the bell on sends its schedule and a failed save does not`() = notificationTest { subject ->
        subject.mindfulness.saveShouldFail = true
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMindfulness(true))
        runCurrent()
        assertTrue(subject.analytics.events.isEmpty())

        subject.mindfulness.saveShouldFail = false
        subject.viewModel.onIntent(NotificationSettingsIntent.ToggleMindfulness(true))
        runCurrent()

        val settings = subject.mindfulness.state.value
        assertEquals(
            listOf("bell_schedule_set" to mapOf<String, Any?>("interval_min" to settings.intervalMinutes, "window_hours" to 14)),
            subject.analytics.events,
        )
    }
}
