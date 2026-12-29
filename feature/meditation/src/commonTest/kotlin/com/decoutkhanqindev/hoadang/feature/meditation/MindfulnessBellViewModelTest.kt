package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.MindfulnessSheetValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.MindfulnessBellViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellIntent
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_choose_one_day
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_needs_permission
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_open_settings
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MindfulnessBellViewModelTest {
    private class Subject(
        val viewModel: MindfulnessBellViewModel,
        val repository: FakeMindfulnessSettingsRepository,
        val bells: FakeBellManager,
        val sound: FakeSoundManager,
        val analytics: FakeAnalytics,
        val effects: List<MindfulnessBellEffect>,
    )

    private fun mindfulnessTest(
        settings: MindfulnessSettings = defaultMindfulnessSettings(),
        permission: PermissionStatus = PermissionStatus.GRANTED,
        canScheduleExact: Boolean = true,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val repository = FakeMindfulnessSettingsRepository(settings)
        val bells = FakeBellManager(canScheduleExact)
        val sound = FakeSoundManager()
        val analytics = FakeAnalytics()
        viewModelTest(
            create = {
                MindfulnessBellViewModel(
                    observeMindfulnessSettingsUseCase = ObserveMindfulnessSettingsUseCase(repository),
                    saveMindfulnessSettingsUseCase = SaveMindfulnessSettingsUseCase(repository, bells),
                    planBellsUseCase = PlanBellsUseCase(repository, NotificationLimits(60, null, null)),
                    permissionManager = FakePermissionManager(permission),
                    bellManager = bells,
                    soundManager = sound,
                    analytics = analytics,
                    clock = SchedulerClock(instantAt("2026-12-08T10:12"), testScheduler),
                    timeZone = { TimeZone.UTC },
                )
            },
            effects = { it.effect },
        ) { viewModel, effects -> block(Subject(viewModel, repository, bells, sound, analytics, effects)) }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `saved settings and the next bell fill the screen`() = mindfulnessTest { subject ->
        assertFalse(subject.state.isLoading)
        assertTrue(subject.state.isEnabled)
        assertEquals(30, subject.state.intervalMinutes)
        assertEquals(BellSoundValue.SMALL, subject.state.bell)
        assertEquals(LocalTime(10, 30), subject.state.nextAt)
    }

    @Test
    fun `F11-5 the last day cannot be removed`() = mindfulnessTest(settings = defaultMindfulnessSettings(days = setOf(DayOfWeek.MONDAY))) { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleDay(DayOfWeek.MONDAY))
        runCurrent()

        assertEquals(listOf<MindfulnessBellEffect>(MindfulnessBellEffect.ShowMessage(Res.string.mindfulness_choose_one_day)), subject.effects)
        assertEquals(setOf(DayOfWeek.MONDAY), subject.repository.state.value.days)
        assertEquals(0, subject.bells.rescheduleCount)
    }

    @Test
    fun `a changed day is saved and the bells are planned again`() = mindfulnessTest { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleDay(DayOfWeek.SUNDAY))
        runCurrent()

        assertTrue(DayOfWeek.SUNDAY in subject.repository.state.value.days)
        assertTrue(DayOfWeek.SUNDAY in subject.state.days)
        assertEquals(1, subject.bells.rescheduleCount)
    }

    @Test
    fun `an older save arriving late does not undo a newer change`() = mindfulnessTest { subject ->
        subject.repository.saveDelayMillis = 100
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleDay(DayOfWeek.SUNDAY))
        advanceTimeBy(50)
        subject.viewModel.onIntent(MindfulnessBellIntent.SelectInterval(45))
        advanceTimeBy(51)
        runCurrent()

        assertEquals(45, subject.state.intervalMinutes)
        advanceUntilIdle()
        assertTrue(DayOfWeek.SUNDAY in subject.repository.state.value.days)
        assertEquals(45, subject.repository.state.value.intervalMinutes)
    }

    @Test
    fun `turning on with notifications allowed saves at once`() = mindfulnessTest(settings = defaultMindfulnessSettings(isEnabled = false)) { subject ->
        assertEquals(null, subject.state.nextAt)

        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleBell(true))
        runCurrent()

        assertTrue(subject.repository.state.value.isEnabled)
        assertEquals(LocalTime(10, 30), subject.state.nextAt)
    }

    @Test
    fun `turning on without permission asks first and a refusal shows the settings toast`() = mindfulnessTest(
        settings = defaultMindfulnessSettings(isEnabled = false),
        permission = PermissionStatus.DENIED,
    ) { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleBell(true))
        runCurrent()
        assertEquals(listOf<MindfulnessBellEffect>(MindfulnessBellEffect.RequestNotificationPermission), subject.effects)
        assertFalse(subject.state.isEnabled)

        subject.viewModel.onIntent(MindfulnessBellIntent.NotificationPermissionResult(isGranted = false))
        runCurrent()

        assertEquals(
            MindfulnessBellEffect.ShowMessage(Res.string.mindfulness_needs_permission, Res.string.mindfulness_open_settings),
            subject.effects.last(),
        )
        assertFalse(subject.repository.state.value.isEnabled)
    }

    @Test
    fun `granting permission turns the bell on`() = mindfulnessTest(
        settings = defaultMindfulnessSettings(isEnabled = false),
        permission = PermissionStatus.DENIED,
    ) { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleBell(true))
        subject.viewModel.onIntent(MindfulnessBellIntent.NotificationPermissionResult(isGranted = true))
        runCurrent()

        assertTrue(subject.repository.state.value.isEnabled)
    }

    @Test
    fun `a blocked permission goes straight to the settings toast`() = mindfulnessTest(
        settings = defaultMindfulnessSettings(isEnabled = false),
        permission = PermissionStatus.BLOCKED,
    ) { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleBell(true))
        subject.viewModel.onIntent(MindfulnessBellIntent.OpenNotificationSettings)
        runCurrent()

        assertEquals(
            listOf(
                MindfulnessBellEffect.ShowMessage(Res.string.mindfulness_needs_permission, Res.string.mindfulness_open_settings),
                MindfulnessBellEffect.OpenNotificationSettings,
            ),
            subject.effects,
        )
    }

    @Test
    fun `the window start is saved only when the time sheet is confirmed`() = mindfulnessTest { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ShowSheet(MindfulnessSheetValue.WINDOW_START))
        assertEquals(7 * 60, subject.state.draftMinuteOfDay)
        subject.viewModel.onIntent(MindfulnessBellIntent.ChangeDraftTime(6 * 60 + 30))
        runCurrent()
        assertEquals(LocalTime(7, 0), subject.repository.state.value.windowStart)

        subject.viewModel.onIntent(MindfulnessBellIntent.ConfirmTime)
        runCurrent()

        assertEquals(LocalTime(6, 30), subject.repository.state.value.windowStart)
        assertEquals(null, subject.state.sheet)
    }

    @Test
    fun `choosing a bell saves it plays it and closes the sheet`() = mindfulnessTest { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.ShowSheet(MindfulnessSheetValue.BELL))
        subject.viewModel.onIntent(MindfulnessBellIntent.SelectBell(BellSoundValue.KHANH.id))
        runCurrent()

        assertEquals(BellSoundValue.KHANH.id, subject.repository.state.value.bellId)
        assertEquals(listOf(BellSoundValue.KHANH.id), subject.sound.played)
        assertEquals(null, subject.state.sheet)
    }

    @Test
    fun `the interval chip is saved`() = mindfulnessTest { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.SelectInterval(45))
        runCurrent()

        assertEquals(45, subject.repository.state.value.intervalMinutes)
        assertEquals(45, subject.state.intervalMinutes)
    }

    @Test
    fun `the late bell warning follows the exact alarm permission`() = mindfulnessTest(canScheduleExact = false) { subject ->
        assertFalse(subject.state.canScheduleExact)

        subject.bells.canScheduleExact.value = true
        runCurrent()

        assertTrue(subject.state.canScheduleExact)
    }

    @Test
    fun `turning the bell on and changing the interval send the schedule`() = mindfulnessTest(
        settings = defaultMindfulnessSettings(isEnabled = false),
    ) { subject ->
        subject.viewModel.onIntent(MindfulnessBellIntent.SelectInterval(15))
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleBell(true))
        subject.viewModel.onIntent(MindfulnessBellIntent.SelectInterval(45))
        subject.viewModel.onIntent(MindfulnessBellIntent.ToggleBell(false))
        runCurrent()

        assertEquals(
            listOf(
                "bell_schedule_set" to mapOf<String, Any?>("interval_min" to 15, "window_hours" to 14),
                "bell_schedule_set" to mapOf<String, Any?>("interval_min" to 45, "window_hours" to 14),
            ),
            subject.analytics.events,
        )
    }
}
