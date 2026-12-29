package com.decoutkhanqindev.hoadang.feature.practice

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.GetChantPhrasesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.RecordPracticeSessionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveMalaProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveMalaSettingsUseCase
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.MalaViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaIntent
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
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class MalaViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private class Subject(
        val viewModel: MalaViewModel,
        val settings: FakePracticeSettingsRepository,
        val practice: FakePracticeRepository,
        val awake: FakeScreenAwakeManager,
        val analytics: FakeAnalytics,
        val time: TestTimeSource,
        val effects: List<MalaEffect>,
    )

    private fun malaTest(
        settings: FakePracticeSettingsRepository = FakePracticeSettingsRepository(),
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val practice = FakePracticeRepository()
            val awake = FakeScreenAwakeManager()
            val analytics = FakeAnalytics()
            val time = TestTimeSource()
            val viewModel = MalaViewModel(
                observePracticeSettingsUseCase = ObservePracticeSettingsUseCase(settings),
                observeTodayPracticeUseCase = ObserveTodayPracticeUseCase(practice),
                getChantPhrasesUseCase = GetChantPhrasesUseCase(PhraseContentRepository()),
                saveMalaSettingsUseCase = SaveMalaSettingsUseCase(settings),
                saveMalaProgressUseCase = SaveMalaProgressUseCase(settings),
                recordPracticeSessionUseCase = RecordPracticeSessionUseCase(practice),
                screenAwakeManager = awake,
                analytics = analytics,
                clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
                timeSource = time,
            )
            val effects = mutableListOf<MalaEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, settings, practice, awake, analytics, time, effects))
            } finally {
                viewModel.viewModelScope.cancel()
                runCurrent()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.count(subject: Subject, times: Int, gapMillis: Long = 400) {
        repeat(times) {
            subject.time += gapMillis.milliseconds
            subject.viewModel.onIntent(MalaIntent.Bead.Count(isSwipe = false))
        }
        runCurrent()
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `F09-7 the last bead completes the round and the next starts round 2`() = malaTest { subject ->
        count(subject, 108)

        assertTrue(subject.state.isRoundComplete)
        assertEquals(108, subject.state.bead)
        assertEquals(1, subject.state.round)
        assertEquals(MalaEffect.PlayBeadFeedback(isRoundEnd = true, isSwipe = false), subject.effects.last())

        count(subject, 1)

        assertFalse(subject.state.isRoundComplete)
        assertEquals(1, subject.state.bead)
        assertEquals(2, subject.state.round)
    }

    @Test
    fun `N8 the bead feedback tells a swipe from a tap`() = malaTest { subject ->
        count(subject, 1)
        assertEquals(MalaEffect.PlayBeadFeedback(isRoundEnd = false, isSwipe = false), subject.effects.last())

        subject.time += 400.milliseconds
        subject.viewModel.onIntent(MalaIntent.Bead.Count(isSwipe = true))
        runCurrent()
        assertEquals(MalaEffect.PlayBeadFeedback(isRoundEnd = false, isSwipe = true), subject.effects.last())
    }

    @Test
    fun `F09-7 anti mistouch drops a count 250 ms after the last one`() = malaTest { subject ->
        count(subject, 1)
        count(subject, 1, gapMillis = 250)
        assertEquals(1, subject.state.bead)

        subject.viewModel.onIntent(MalaIntent.Settings.ToggleAntiMistouch(isEnabled = false))
        count(subject, 1, gapMillis = 250)
        assertEquals(2, subject.state.bead)
    }

    @Test
    fun `F09-7 a paused string does not count`() = malaTest { subject ->
        count(subject, 3)
        subject.viewModel.onIntent(MalaIntent.Session.Pause)
        count(subject, 2)

        assertEquals(3, subject.state.bead)
        assertTrue(subject.state.isPaused)
    }

    @Test
    fun `F09-8 changing beads per round in the middle asks and then restarts`() = malaTest { subject ->
        count(subject, 42)
        subject.viewModel.onIntent(MalaIntent.Settings.SelectBeadsPerRound(54))
        assertEquals(54, subject.state.settings.pendingBeadsPerRound)
        assertEquals(108, subject.state.beadsPerRound)

        subject.viewModel.onIntent(MalaIntent.Settings.ConfirmBeadsPerRound)
        runCurrent()

        assertEquals(54, subject.state.beadsPerRound)
        assertEquals(0, subject.state.bead)
        assertEquals(1, subject.state.round)
        assertEquals(42, subject.state.todayBeads)
        assertEquals(54, subject.settings.state.value.mala.beadsPerRound)
    }

    @Test
    fun `F09-9 each bead is saved and an open string reopens paused`() = malaTest(
        settings = FakePracticeSettingsRepository(defaultPracticeSettings(malaProgress = MalaProgress(bead = 42, round = 2, isInProgress = true))),
    ) { subject ->
        assertTrue(subject.state.isPaused)
        assertEquals(42, subject.state.bead)
        assertEquals(2, subject.state.round)

        subject.viewModel.onIntent(MalaIntent.Session.Resume)
        count(subject, 1)

        assertEquals(MalaProgress(bead = 43, round = 2, isInProgress = true), subject.settings.state.value.malaProgress)
    }

    @Test
    fun `F09-10 session minutes leave out the paused time`() = malaTest { subject ->
        count(subject, 1)
        subject.time += 5.minutes
        subject.viewModel.onIntent(MalaIntent.Session.Pause)
        subject.time += 3.minutes
        subject.viewModel.onIntent(MalaIntent.Session.Resume)
        subject.time += 2.minutes
        subject.viewModel.onIntent(MalaIntent.Session.Pause)
        runCurrent()

        assertEquals(7, subject.state.sessionMinutes)
        assertEquals(PracticeType.MALA, subject.practice.sessions.first().type)
        assertEquals(1, subject.practice.sessions.sumOf { it.count })
    }

    @Test
    fun `the screen stays awake only while counting`() = malaTest { subject ->
        assertTrue("mala" in subject.awake.owners)
        subject.viewModel.onIntent(MalaIntent.Session.Pause)
        assertFalse("mala" in subject.awake.owners)
        subject.viewModel.onIntent(MalaIntent.Session.Resume)
        assertTrue("mala" in subject.awake.owners)
    }

    @Test
    fun `choosing a preset phrase saves it and closes the sheet`() = malaTest { subject ->
        subject.viewModel.onIntent(MalaIntent.Phrase.ShowPhraseSheet)
        subject.viewModel.onIntent(MalaIntent.Phrase.SelectPhrase("none"))
        runCurrent()

        assertFalse(subject.state.phrase.showSheet)
        assertEquals(null, subject.state.phrase.phraseText)
        assertEquals("none", subject.settings.state.value.mala.phraseId)
    }

    @Test
    fun `a custom phrase needs text before it can be saved`() = malaTest { subject ->
        subject.viewModel.onIntent(MalaIntent.Phrase.ShowPhraseSheet)
        subject.viewModel.onIntent(MalaIntent.Phrase.SelectPhrase("custom"))
        subject.viewModel.onIntent(MalaIntent.Phrase.ConfirmPhrase)
        assertTrue(subject.state.phrase.showSheet)

        subject.viewModel.onIntent(MalaIntent.Phrase.ChangeCustomPhrase("Câu của tôi"))
        subject.viewModel.onIntent(MalaIntent.Phrase.ConfirmPhrase)
        runCurrent()

        assertFalse(subject.state.phrase.showSheet)
        assertEquals("Câu của tôi", subject.state.phrase.phraseText)
        assertEquals("custom", subject.settings.state.value.mala.phraseId)
    }

    @Test
    fun `pausing sends the counted beads and time once and an empty string sends nothing`() = malaTest { subject ->
        subject.time += 1.minutes
        subject.viewModel.onIntent(MalaIntent.Session.Pause)
        assertTrue(subject.analytics.events.isEmpty())

        subject.viewModel.onIntent(MalaIntent.Session.Resume)
        count(subject, 5, gapMillis = 2_000)
        subject.viewModel.onIntent(MalaIntent.Session.Pause)
        subject.viewModel.onIntent(MalaIntent.NavigateBack)
        runCurrent()

        assertEquals(
            listOf(
                MalaViewModel.EVENT_MO_SESSION_END to
                    mapOf<String, Any?>("tool" to "mala", "taps" to 5, "duration_s" to 10, "auto" to false),
            ),
            subject.analytics.events,
        )
    }
}
