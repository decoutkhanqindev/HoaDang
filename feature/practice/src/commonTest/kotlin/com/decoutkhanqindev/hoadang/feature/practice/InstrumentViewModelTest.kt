package com.decoutkhanqindev.hoadang.feature.practice

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.RecordPracticeSessionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveInstrumentSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveStrikeCountUseCase
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.InstrumentViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.strikeVolume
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
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class InstrumentViewModelTest {
    private class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
        override fun now(): Instant = start + scheduler.currentTime.milliseconds
    }

    private class Subject(
        val viewModel: InstrumentViewModel,
        val settings: FakePracticeSettingsRepository,
        val practice: FakePracticeRepository,
        val awake: FakeScreenAwakeManager,
        val analytics: FakeAnalytics,
        val effects: List<InstrumentEffect>,
    )

    private fun instrumentTest(
        start: String = "2026-12-08T08:00",
        settings: FakePracticeSettingsRepository = FakePracticeSettingsRepository(),
        isIos: Boolean = false,
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val practice = FakePracticeRepository()
            val awake = FakeScreenAwakeManager()
            val analytics = FakeAnalytics()
            val viewModel = InstrumentViewModel(
                observePracticeSettingsUseCase = ObservePracticeSettingsUseCase(settings),
                saveInstrumentSettingsUseCase = SaveInstrumentSettingsUseCase(settings),
                saveStrikeCountUseCase = SaveStrikeCountUseCase(settings),
                recordPracticeSessionUseCase = RecordPracticeSessionUseCase(practice),
                soundManager = FakeSoundManager(),
                screenAwakeManager = awake,
                appInfoManager = FakeAppInfoManager(isIos = isIos),
                analytics = analytics,
                clock = SchedulerClock(LocalDateTime.parse(start).toInstant(TimeZone.UTC), testScheduler),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<InstrumentEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, settings, practice, awake, analytics, effects))
            } finally {
                viewModel.viewModelScope.cancel()
                runCurrent()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.strike(subject: Subject, times: Int, gapMillis: Long = 100) {
        repeat(times) {
            subject.viewModel.onIntent(InstrumentIntent.Strike.Strike)
            advanceTimeBy(gapMillis)
        }
        runCurrent()
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `F09-1 one hundred strikes add one hundred today and all time and are saved`() = instrumentTest(
        settings = FakePracticeSettingsRepository(defaultPracticeSettings(strikes = StrikeCount(LocalDate(2026, 12, 8), 10, 1000))),
    ) { subject ->
        strike(subject, 100)
        advanceTimeBy(InstrumentViewModel.SAVE_DELAY_MILLIS + 1)
        runCurrent()

        assertEquals(110, subject.state.todayCount)
        assertEquals(1100, subject.state.allTimeCount)
        assertEquals(StrikeCount(LocalDate(2026, 12, 8), 110, 1100), subject.settings.state.value.strikes)
    }

    @Test
    fun `F09-2 fast strikes get quieter down to 0_7 and a slow one is full again`() {
        var volume = 1f
        val volumes = mutableListOf<Float>()
        volume = strikeVolume(volume, null).also { volumes += it }
        repeat(9) { volume = strikeVolume(volume, 100).also { volumes += it } }

        assertEquals(1f, volumes[0])
        assertTrue(abs(volumes[1] - 0.94f) < 0.001f)
        assertTrue(abs(volumes[2] - 0.8836f) < 0.001f)
        assertEquals(0.7f, volumes.last())
        assertEquals(1f, strikeVolume(volume, 150))
    }

    @Test
    fun `F09-3 midnight resets today and keeps all time`() = instrumentTest(start = "2026-12-08T23:59") { subject ->
        strike(subject, 5)
        advanceTimeBy(2.minutes)
        runCurrent()

        assertEquals(0, subject.state.todayCount)
        assertEquals(5, subject.state.allTimeCount)
    }

    @Test
    fun `F09-4 the goal is announced once and a lower goal does not announce again`() = instrumentTest { subject ->
        strike(subject, 108)
        assertTrue(subject.state.isGoalReached)
        strike(subject, 5)
        subject.viewModel.onIntent(InstrumentIntent.Goal.ShowGoalSheet)
        subject.viewModel.onIntent(InstrumentIntent.Goal.SelectGoal(54))
        subject.viewModel.onIntent(InstrumentIntent.Goal.ConfirmGoal)
        strike(subject, 1)

        assertEquals(114, subject.state.todayCount)
        assertEquals(54, subject.state.goal)
        assertEquals(1, subject.effects.count { it == InstrumentEffect.PlayGoalHaptic })
    }

    @Test
    fun `F09-5 reset is immediate at 8 strikes and asks first at 54`() = instrumentTest { subject ->
        strike(subject, 8)
        subject.viewModel.onIntent(InstrumentIntent.Strike.RequestReset)
        assertEquals(0, subject.state.todayCount)
        assertFalse(subject.state.showResetConfirm)

        strike(subject, 54)
        subject.viewModel.onIntent(InstrumentIntent.Strike.RequestReset)
        assertTrue(subject.state.showResetConfirm)
        assertEquals(54, subject.state.todayCount)
        subject.viewModel.onIntent(InstrumentIntent.Strike.ConfirmReset)
        assertEquals(0, subject.state.todayCount)
        assertEquals(62, subject.state.allTimeCount)
    }

    @Test
    fun `F09-6 auto strikes follow the tempo and stop when the app goes to the background`() = instrumentTest { subject ->
        subject.viewModel.onIntent(InstrumentIntent.Auto.StartAuto)
        runCurrent()
        assertTrue("instrument" in subject.awake.owners)

        advanceTimeBy(3.seconds)
        runCurrent()
        assertEquals(3, subject.effects.count { it == InstrumentEffect.AutoBeat })

        subject.viewModel.onIntent(InstrumentIntent.Auto.ChangeTempo(120))
        advanceTimeBy(2.seconds)
        runCurrent()
        assertTrue(subject.effects.count { it == InstrumentEffect.AutoBeat } >= 5)

        subject.viewModel.onIntent(InstrumentIntent.Auto.PauseForBackground)
        val beats = subject.effects.count { it == InstrumentEffect.AutoBeat }
        advanceTimeBy(5.seconds)
        runCurrent()

        assertFalse(subject.state.auto.isRunning)
        assertEquals(beats, subject.effects.count { it == InstrumentEffect.AutoBeat })
        assertFalse("instrument" in subject.awake.owners)
    }

    @Test
    fun `leaving records the strikes of the session`() = instrumentTest { subject ->
        strike(subject, 12)
        subject.viewModel.onIntent(InstrumentIntent.NavigateBack)
        runCurrent()

        assertEquals(PracticeType.MO, subject.practice.sessions.single().type)
        assertEquals(12, subject.practice.sessions.single().count)
        assertEquals(InstrumentEffect.NavigateBack, subject.effects.last())
    }

    private fun sessionEnd(tool: String, taps: Int, durationSeconds: Int, isAuto: Boolean) =
        InstrumentViewModel.EVENT_MO_SESSION_END to
            mapOf<String, Any?>("tool" to tool, "taps" to taps, "duration_s" to durationSeconds, "auto" to isAuto)

    @Test
    fun `each instrument sends its own session when switching and leaving`() = instrumentTest { subject ->
        strike(subject, 20)
        subject.viewModel.onIntent(InstrumentIntent.Strike.SelectInstrument(InstrumentValue.BELL))
        strike(subject, 3, gapMillis = 1_000)
        subject.viewModel.onIntent(InstrumentIntent.NavigateBack)
        runCurrent()

        assertEquals(
            listOf(sessionEnd("mo", 20, 2, isAuto = false), sessionEnd("bell", 3, 3, isAuto = false)),
            subject.analytics.events,
        )
    }

    @Test
    fun `a session with automatic strikes says so and the next manual one does not`() = instrumentTest { subject ->
        subject.viewModel.onIntent(InstrumentIntent.Auto.StartAuto)
        strike(subject, 2, gapMillis = 1_000)
        subject.viewModel.onIntent(InstrumentIntent.Auto.PauseForBackground)
        strike(subject, 1, gapMillis = 1_000)
        subject.viewModel.onIntent(InstrumentIntent.Auto.PauseForBackground)
        runCurrent()

        assertEquals(
            listOf(sessionEnd("mo", 2, 2, isAuto = true), sessionEnd("mo", 1, 1, isAuto = false)),
            subject.analytics.events,
        )
    }

    @Test
    fun `leaving without a strike sends no session`() = instrumentTest { subject ->
        subject.viewModel.onIntent(InstrumentIntent.Auto.PauseForBackground)
        subject.viewModel.onIntent(InstrumentIntent.NavigateBack)
        runCurrent()

        assertTrue(subject.analytics.events.isEmpty())
    }
}
