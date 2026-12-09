package com.decoutkhanqindev.hoadang.feature.onboarding

import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.RescheduleRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.CompleteOnboardingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.InterestValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.OnboardingStepValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.PlatformValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.OnboardingViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingEffect
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private class Subject(
        val viewModel: OnboardingViewModel,
        val displaySettings: FakeDisplaySettingsRepository,
        val appShellSettings: FakeAppShellSettingsRepository,
        val reminderScheduler: FakeReminderScheduler,
        val permission: FakePermissionManager,
        val analytics: FakeAnalytics,
        val effects: List<OnboardingEffect>,
    )

    private val fixedInstant = Instant.parse("2026-12-08T00:00:00Z")
    private val fixedClock = object : Clock {
        override fun now(): Instant = fixedInstant
    }
    private val fixedTimeZone = TimeZone.of("Asia/Ho_Chi_Minh")
    private val fixedToday = LocalDate(2026, 12, 8)

    private fun onboardingTest(
        displaySettings: DisplaySettings = defaultDisplaySettings(),
        permission: PermissionStatus = PermissionStatus.GRANTED,
        isIos: Boolean = false,
        reminderScheduler: FakeReminderScheduler = FakeReminderScheduler(),
        isWidgetSettingsFailing: Boolean = false,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val displaySettingsRepo = FakeDisplaySettingsRepository(displaySettings)
        val appShellSettingsRepo = FakeAppShellSettingsRepository(defaultAppShellSettings())
        val reminderSettingsRepo = FakeReminderSettingsRepository(defaultReminderSettings())
        val calendarRepo = FakeCalendarRepository()
        val contentRepo = FakeContentRepository()
        val deceasedRepo = FakeDeceasedRepository()
        val personalEventRepo = FakePersonalEventRepository()
        val occasionRepo = FakeOccasionRepository()
        val widgetSettingsRepo = FakeWidgetSettingsRepository(isFailing = isWidgetSettingsFailing)
        val rescheduleRemindersUseCase = RescheduleRemindersUseCase(reminderScheduler)
        val permissionManager = FakePermissionManager(permission)
        val analytics = FakeAnalytics()
        val appInfoManager = FakeAppInfoManager(isIos = isIos)
        val observeDayItemsUseCase = ObserveDayItemsUseCase(deceasedRepo, personalEventRepo, occasionRepo, contentRepo)
        val observeMonthGridUseCase = ObserveMonthGridUseCase(calendarRepo, deceasedRepo, occasionRepo, contentRepo)

        viewModelTest(
            create = {
                OnboardingViewModel(
                    observeDisplaySettingsUseCase = ObserveDisplaySettingsUseCase(displaySettingsRepo),
                    saveDisplaySettingsUseCase = SaveDisplaySettingsUseCase(displaySettingsRepo),
                    getCalendarDayUseCase = GetCalendarDayUseCase(calendarRepo, contentRepo),
                    observeUpcomingUseCase = ObserveUpcomingUseCase(deceasedRepo, personalEventRepo, occasionRepo, contentRepo),
                    observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminderSettingsRepo),
                    rescheduleRemindersUseCase = rescheduleRemindersUseCase,
                    completeOnboardingUseCase = CompleteOnboardingUseCase(appShellSettingsRepo),
                    buildWidgetSnapshotUseCase = BuildWidgetSnapshotUseCase(
                        calendarRepository = calendarRepo,
                        deceasedRepository = deceasedRepo,
                        occasionRepository = occasionRepo,
                        contentRepository = contentRepo,
                        widgetSettingsRepository = widgetSettingsRepo,
                        observeDayItems = observeDayItemsUseCase,
                        observeMonthGrid = observeMonthGridUseCase,
                    ),
                    permissionManager = permissionManager,
                    analytics = analytics,
                    appInfoManager = appInfoManager,
                    clock = fixedClock,
                    timeZone = { fixedTimeZone },
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, displaySettingsRepo, appShellSettingsRepo, reminderScheduler, permissionManager, analytics, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `default fontLevel is NORMAL and interest is BOTH from saved settings`() = onboardingTest(
        displaySettings = DisplaySettings(fontLevel = "normal", themeMode = "system", interest = "both"),
    ) { subject ->
        assertEquals(FontLevelValue.NORMAL, subject.state.fontLevel)
        assertEquals(InterestValue.BOTH, subject.state.interest)
    }

    @Test
    fun `default preview shows today date`() = onboardingTest { subject ->
        assertNotNull(subject.state.preview)
        assertEquals("8", subject.state.preview?.solarDay)
    }

    @Test
    fun `platform is ANDROID when AppInfoManager isIos is false`() = onboardingTest(isIos = false) { subject ->
        assertEquals(PlatformValue.ANDROID, subject.state.platform)
    }

    @Test
    fun `platform is IPHONE when AppInfoManager isIos is true`() = onboardingTest(isIos = true) { subject ->
        assertEquals(PlatformValue.IPHONE, subject.state.platform)
    }

    @Test
    fun `SelectFontLevel LARGE saves fontLevel large keeping themeMode`() = onboardingTest(
        displaySettings = DisplaySettings(fontLevel = "normal", themeMode = "dark", interest = "both"),
    ) { subject ->
        subject.viewModel.onIntent(OnboardingIntent.TextSize.SelectFontLevel(FontLevelValue.LARGE))
        runCurrent()

        assertEquals(FontLevelValue.LARGE, subject.state.fontLevel)
        assertEquals("large", subject.displaySettings.state.value.fontLevel)
        assertEquals("dark", subject.displaySettings.state.value.themeMode)
    }

    @Test
    fun `SelectInterest PRACTICE saves interest practice`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Interests.SelectInterest(InterestValue.PRACTICE))
        runCurrent()

        assertEquals(InterestValue.PRACTICE, subject.state.interest)
        assertEquals("practice", subject.displaySettings.state.value.interest)
    }

    @Test
    fun `StartOnboarding emits NavigateToStep TEXT_SIZE and event onboarding_step step 1 action next`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Welcome.StartOnboarding)
        runCurrent()

        assertEquals(listOf(OnboardingEffect.NavigateToStep(OnboardingStepValue.TEXT_SIZE)), subject.effects)
        assertEquals(1, subject.analytics.events.size)
        assertEquals("onboarding_step", subject.analytics.events[0].first)
        assertEquals(1, subject.analytics.events[0].second["step"])
        assertEquals("next", subject.analytics.events[0].second["action"])
    }

    @Test
    fun `SkipTextSize emits NavigateToStep INTERESTS and event step 2 action skip`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.TextSize.SkipTextSize)
        runCurrent()

        assertEquals(listOf(OnboardingEffect.NavigateToStep(OnboardingStepValue.INTERESTS)), subject.effects)
        assertEquals(1, subject.analytics.events.size)
        assertEquals("onboarding_step", subject.analytics.events[0].first)
        assertEquals(2, subject.analytics.events[0].second["step"])
        assertEquals("skip", subject.analytics.events[0].second["action"])
    }

    @Test
    fun `ContinueInterests emits NavigateToStep REMINDERS`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Interests.ContinueInterests)
        runCurrent()

        assertEquals(listOf(OnboardingEffect.NavigateToStep(OnboardingStepValue.REMINDERS)), subject.effects)
    }

    @Test
    fun `SkipOnboarding records completion and emits NavigateToToday sends onboarding_step step 1 skip only`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Welcome.SkipOnboarding)
        runCurrent()

        assertTrue(subject.appShellSettings.state.value.isOnboardingDone)
        assertEquals(listOf(OnboardingEffect.NavigateToToday), subject.effects)
        assertEquals(1, subject.analytics.events.size)
        assertEquals("onboarding_step", subject.analytics.events[0].first)
        assertEquals(1, subject.analytics.events[0].second["step"])
        assertEquals("skip", subject.analytics.events[0].second["action"])
    }

    @Test
    fun `EnableReminders when GRANTED sets isGranted true calls reschedule once emits NavigateToStep WIDGET after 600ms`() = onboardingTest(
        permission = PermissionStatus.GRANTED,
        reminderScheduler = FakeReminderScheduler(),
    ) { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Reminders.EnableReminders)
        runCurrent()

        assertTrue(subject.state.reminder.isGranted == true)
        assertEquals(1, subject.reminderScheduler.rescheduleCount)

        assertTrue(subject.effects.isEmpty())
        advanceTimeBy(599)
        runCurrent()
        assertTrue(subject.effects.isEmpty())

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(OnboardingEffect.NavigateToStep(OnboardingStepValue.WIDGET)), subject.effects)
    }

    @Test
    fun `EnableReminders when DENIED sets isRequesting true emits RequestNotificationPermission`() = onboardingTest(
        permission = PermissionStatus.DENIED,
    ) { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Reminders.EnableReminders)
        runCurrent()

        assertTrue(subject.state.reminder.isRequesting)
        assertEquals(listOf(OnboardingEffect.RequestNotificationPermission), subject.effects)
    }

    @Test
    fun `NotificationPermissionResult false sets isGranted false emits NavigateToStep WIDGET immediately no reschedule`() = onboardingTest(
        permission = PermissionStatus.DENIED,
    ) { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Reminders.EnableReminders)
        runCurrent()

        subject.viewModel.onIntent(OnboardingIntent.Reminders.NotificationPermissionResult(isGranted = false))
        runCurrent()

        assertFalse(subject.state.reminder.isRequesting)
        assertTrue(subject.state.reminder.isGranted == false)
        assertEquals(0, subject.reminderScheduler.rescheduleCount)
        assertEquals(
            listOf(OnboardingEffect.RequestNotificationPermission, OnboardingEffect.NavigateToStep(OnboardingStepValue.WIDGET)),
            subject.effects,
        )
    }

    @Test
    fun `NotificationPermissionResult true sets isGranted true calls reschedule emits NavigateToStep WIDGET after 600ms`() = onboardingTest(
        permission = PermissionStatus.DENIED,
        reminderScheduler = FakeReminderScheduler(),
    ) { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Reminders.EnableReminders)
        runCurrent()

        subject.viewModel.onIntent(OnboardingIntent.Reminders.NotificationPermissionResult(isGranted = true))
        runCurrent()

        assertFalse(subject.state.reminder.isRequesting)
        assertTrue(subject.state.reminder.isGranted == true)
        assertEquals(1, subject.reminderScheduler.rescheduleCount)

        assertTrue(subject.effects.size == 1)
        advanceTimeBy(600)
        runCurrent()
        assertEquals(
            listOf(OnboardingEffect.RequestNotificationPermission, OnboardingEffect.NavigateToStep(OnboardingStepValue.WIDGET)),
            subject.effects,
        )
    }

    @Test
    fun `EnableReminders when BLOCKED emits NavigateToStep WIDGET immediately without requesting permission`() = onboardingTest(
        permission = PermissionStatus.BLOCKED,
    ) { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Reminders.EnableReminders)
        runCurrent()

        assertEquals(listOf(OnboardingEffect.NavigateToStep(OnboardingStepValue.WIDGET)), subject.effects)
        assertEquals(0, subject.reminderScheduler.rescheduleCount)
    }

    @Test
    fun `FinishOnboarding records completion sends onboarding_complete with font_level interest notif_granted emits NavigateToToday`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Widget.FinishOnboarding)
        runCurrent()

        assertTrue(subject.appShellSettings.state.value.isOnboardingDone)

        val completeEvents = subject.analytics.events.filter { it.first == "onboarding_complete" }
        assertEquals(1, completeEvents.size)
        assertEquals("normal", completeEvents[0].second["font_level"])
        assertEquals("both", completeEvents[0].second["interest"])
        assertEquals(false, completeEvents[0].second["notif_granted"])

        assertEquals(listOf(OnboardingEffect.NavigateToToday), subject.effects)
    }

    @Test
    fun `FinishOnboarding twice emits NavigateToToday only once`() = onboardingTest { subject ->
        subject.viewModel.onIntent(OnboardingIntent.Widget.FinishOnboarding)
        runCurrent()
        subject.viewModel.onIntent(OnboardingIntent.Widget.FinishOnboarding)
        runCurrent()

        assertEquals(listOf(OnboardingEffect.NavigateToToday), subject.effects)
        assertEquals(1, subject.analytics.events.count { it.first == "onboarding_complete" })
    }

    @Test
    fun `reminder sample shows mung 1 thang 11 for Dec 8 2026`() = onboardingTest { subject ->
        val sample = subject.state.reminder.sample
        assertNotNull(sample)
        assertEquals("mùng 1 tháng 11", sample.moonDay)
        assertEquals("thứ Tư", sample.moonWeekday)
        assertEquals("Thứ Ba, 8 tháng 12", sample.eveningDate)
        assertFalse(sample.isFullMoon)
    }

    @Test
    fun `widget sample shows today from the widget snapshot`() = onboardingTest { subject ->
        val sample = assertNotNull(subject.state.widgetSample)
        assertEquals("THỨ BA", sample.weekday)
        assertEquals("8", sample.solarDay)
        assertEquals(12, sample.month)
        assertEquals(2026, sample.year)
        assertEquals("30 tháng 10", sample.lunarDate)
        assertEquals("30/10", sample.lunarDayMonth)
        assertEquals("Bính Ngọ", sample.yearCanChi)
        assertEquals("Bính Thìn", sample.dayCanChi)
        assertEquals(listOf("Dần", "Thìn", "Tỵ"), sample.goodHours)
        assertNull(sample.countdown)
    }

    @Test
    fun `widget sample stays null when the snapshot fails and steps still work`() = onboardingTest(
        isWidgetSettingsFailing = true,
    ) { subject ->
        assertNull(subject.state.widgetSample)
        assertNotNull(subject.state.preview)

        subject.viewModel.onIntent(OnboardingIntent.Widget.FinishOnboarding)
        runCurrent()

        assertEquals(listOf(OnboardingEffect.NavigateToToday), subject.effects)
    }
}
