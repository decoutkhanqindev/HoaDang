package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.FinishMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.GetActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.ObserveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.SaveActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.MeditationViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class MeditationViewModelTest {
    private class Subject(
        val viewModel: MeditationViewModel,
        val repository: FakeMeditationSettingsRepository,
        val practice: FakePracticeRepository,
        val bells: FakeBellManager,
        val sound: FakeSoundManager,
        val analytics: FakeAnalytics,
        val effects: List<MeditationEffect>,
    )

    private fun meditationTest(
        settings: MeditationSettings = defaultMeditationSettings(isIntervalEnabled = true, intervalMinutes = 5),
        active: MeditationSession? = null,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val repository = FakeMeditationSettingsRepository(settings, active)
        val practice = FakePracticeRepository()
        val bells = FakeBellManager()
        val sound = FakeSoundManager()
        val analytics = FakeAnalytics()
        viewModelTest(
            create = {
                MeditationViewModel(
                    observeMeditationSettingsUseCase = ObserveMeditationSettingsUseCase(repository),
                    getActiveMeditationUseCase = GetActiveMeditationUseCase(repository),
                    saveActiveMeditationUseCase = SaveActiveMeditationUseCase(repository),
                    finishMeditationUseCase = FinishMeditationUseCase(repository, practice),
                    bellManager = bells,
                    soundManager = sound,
                    analytics = analytics,
                    clock = SchedulerClock(instantAt("2026-12-08T06:30"), testScheduler),
                )
            },
            effects = { it.effect },
        ) { viewModel, effects -> block(Subject(viewModel, repository, practice, bells, sound, analytics, effects)) }
    }

    private fun TestScope.pass(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    @Test
    fun `F11-6 a new session rings the start bell once and schedules the end`() = meditationTest { subject ->
        assertEquals(listOf("bell_family"), subject.sound.played)
        assertEquals(listOf(SessionBells(instantAt("2026-12-08T06:50"), 20, 5)), subject.bells.scheduled)
        assertEquals(instantAt("2026-12-08T06:30"), subject.repository.saved.value?.startedAt)
        assertEquals(20 * 60, subject.viewModel.state.value.remainingSeconds)
        assertFalse(subject.viewModel.state.value.isLoading)
    }

    @Test
    fun `the session bells are loaded before they ring`() = meditationTest { subject ->
        assertTrue(subject.sound.preloaded.containsAll(listOf("bell_family", "bell_small", "khanh")))
    }

    @Test
    fun `F11-6 pause cancels the bells and resume schedules them after the pause`() = meditationTest { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(1.minutes.inWholeMilliseconds)
        subject.viewModel.onIntent(MeditationIntent.PauseMeditation)
        runCurrent()

        assertTrue(subject.viewModel.state.value.isPaused)
        assertEquals(1, subject.bells.cancelCount)
        assertEquals(19 * 60, subject.viewModel.state.value.remainingSeconds)

        pass(3.minutes.inWholeMilliseconds)
        assertEquals(19 * 60, subject.viewModel.state.value.remainingSeconds)

        subject.viewModel.onIntent(MeditationIntent.ResumeMeditation)
        runCurrent()

        assertFalse(subject.viewModel.state.value.isPaused)
        assertEquals(SessionBells(instantAt("2026-12-08T06:53"), 20, 5), subject.bells.scheduled.last())
        assertEquals(3 * 60, subject.repository.saved.value?.pausedTotalSeconds)
    }

    @Test
    fun `F11-6 ending early records the minutes sat and opens the done screen`() = meditationTest { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(7.minutes.inWholeMilliseconds + 30_000)
        subject.viewModel.onIntent(MeditationIntent.ShowEndConfirm)
        assertTrue(subject.viewModel.state.value.showEndConfirm)
        subject.viewModel.onIntent(MeditationIntent.ConfirmEndMeditation)
        runCurrent()

        assertEquals(listOf<MeditationEffect>(MeditationEffect.NavigateToDone(7)), subject.effects)
        assertEquals(450, subject.practice.sessions.single().durationSeconds)
        assertEquals(PracticeType.MEDITATION, subject.practice.sessions.single().type)
        assertNull(subject.repository.saved.value)
        assertFalse("khanh" in subject.sound.played)
    }

    @Test
    fun `F11-7 the interval bell rings once at the five minute mark while the screen shows`() = meditationTest { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(5.minutes.inWholeMilliseconds + 500)
        pass(30_000)

        assertEquals(listOf("bell_family", "bell_small"), subject.sound.played)
        assertEquals(listOf(true), subject.bells.visibility)
    }

    @Test
    fun `a hidden screen leaves the interval bell to the notification`() = meditationTest { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(false))
        pass(6.minutes.inWholeMilliseconds)
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(1_000)

        assertEquals(listOf("bell_family"), subject.sound.played)
        assertEquals(listOf(true, false, true), subject.bells.visibility)
        assertEquals(14 * 60 - 1, subject.viewModel.state.value.remainingSeconds)
    }

    @Test
    fun `time up puts the ember out then rings the end bell and opens the done screen`() = meditationTest(
        settings = defaultMeditationSettings(durationMinutes = 5),
    ) { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(5.minutes.inWholeMilliseconds)

        assertTrue(subject.viewModel.state.value.isTimeUp)
        assertEquals(listOf("bell_family"), subject.sound.played)
        assertTrue(subject.effects.isEmpty())

        pass(MeditationViewModel.EMBER_OUT_MILLIS)

        assertEquals(listOf("bell_family", "khanh"), subject.sound.played)
        assertEquals(listOf<MeditationEffect>(MeditationEffect.NavigateToDone(5)), subject.effects)
        assertEquals(300, subject.practice.sessions.single().durationSeconds)
    }

    @Test
    fun `an interval as long as the session is dropped`() = meditationTest(
        settings = defaultMeditationSettings(durationMinutes = 5, isIntervalEnabled = true, intervalMinutes = 5),
    ) { subject ->
        assertNull(subject.viewModel.state.value.intervalMinutes)
        assertNull(subject.bells.scheduled.single().intervalMinutes)
    }

    @Test
    fun `F11-9 a running session continues without a new start bell`() = meditationTest(
        active = MeditationSession(instantAt("2026-12-08T06:20"), 20 * 60, pausedAt = null, pausedTotalSeconds = 0),
    ) { subject ->
        assertEquals(10 * 60, subject.viewModel.state.value.remainingSeconds)
        assertTrue(subject.sound.played.isEmpty())
        assertEquals(listOf(SessionBells(instantAt("2026-12-08T06:40"), 20, 5)), subject.bells.scheduled)
    }

    @Test
    fun `F11-9 an overdue session is recorded in full and opens the done screen`() = meditationTest(
        active = MeditationSession(instantAt("2026-12-08T06:00"), 20 * 60, pausedAt = null, pausedTotalSeconds = 0),
    ) { subject ->
        assertEquals(listOf<MeditationEffect>(MeditationEffect.NavigateToDone(20)), subject.effects)
        assertEquals(20 * 60, subject.practice.sessions.single().durationSeconds)
        assertTrue(subject.sound.played.isEmpty())
    }

    @Test
    fun `a paused session stays paused when reopened`() = meditationTest(
        active = MeditationSession(instantAt("2026-12-08T06:20"), 20 * 60, pausedAt = instantAt("2026-12-08T06:25"), pausedTotalSeconds = 0),
    ) { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(2.minutes.inWholeMilliseconds)

        assertTrue(subject.viewModel.state.value.isPaused)
        assertEquals(15 * 60, subject.viewModel.state.value.remainingSeconds)
        assertTrue(subject.bells.scheduled.isEmpty())
    }

    @Test
    fun `a running session restores its bells when reopened`() = meditationTest(
        active = MeditationSession(instantAt("2026-12-08T06:20"), 20 * 60, pausedAt = null, pausedTotalSeconds = 0),
    ) { subject ->
        assertEquals(listOf(SessionBells(instantAt("2026-12-08T06:40"), 20, 5)), subject.bells.scheduled)
    }

    private fun meditationEnd(plannedMinutes: Int, actualMinutes: Int, isCompleted: Boolean) =
        MeditationViewModel.EVENT_MEDITATION_END to
            mapOf<String, Any?>("planned_min" to plannedMinutes, "actual_min" to actualMinutes, "completed" to isCompleted)

    @Test
    fun `ending early sends the planned and sat minutes as not completed`() = meditationTest { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(7.minutes.inWholeMilliseconds + 30_000)
        assertTrue(subject.analytics.events.isEmpty())
        subject.viewModel.onIntent(MeditationIntent.ConfirmEndMeditation)
        subject.viewModel.onIntent(MeditationIntent.ConfirmEndMeditation)
        runCurrent()

        assertEquals(listOf(meditationEnd(20, 7, isCompleted = false)), subject.analytics.events)
    }

    @Test
    fun `sitting the whole time sends a completed session once`() = meditationTest(
        settings = defaultMeditationSettings(durationMinutes = 5),
    ) { subject ->
        subject.viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(true))
        pass(6.minutes.inWholeMilliseconds)

        assertEquals(listOf(meditationEnd(5, 5, isCompleted = true)), subject.analytics.events)
    }

    @Test
    fun `an overdue session reopened later counts as completed`() = meditationTest(
        active = MeditationSession(instantAt("2026-12-08T06:00"), 20 * 60, pausedAt = null, pausedTotalSeconds = 0),
    ) { subject ->
        assertEquals(listOf(meditationEnd(20, 20, isCompleted = true)), subject.analytics.events)
    }
}
