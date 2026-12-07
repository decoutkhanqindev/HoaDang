package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.MeditationPrepareViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class MeditationPrepareViewModelTest {
    private fun prepareTest(block: suspend TestScope.(MeditationPrepareViewModel, List<MeditationPrepareEffect>) -> Unit) = viewModelTest(
        create = { MeditationPrepareViewModel(clock = SchedulerClock(instantAt("2026-12-08T06:30"), testScheduler)) },
        effects = { it.effect },
        block = block,
    )

    @Test
    fun `the countdown goes from ten to the session`() = prepareTest { viewModel, effects ->
        assertEquals(10, viewModel.state.value.secondsLeft)
        advanceTimeBy(3_000)
        runCurrent()
        assertEquals(7, viewModel.state.value.secondsLeft)
        assertEquals(emptyList(), effects)

        advanceTimeBy(7_000)
        runCurrent()

        assertEquals(listOf<MeditationPrepareEffect>(MeditationPrepareEffect.NavigateToMeditation), effects)
    }

    @Test
    fun `skip goes in at once and the countdown does not fire again`() = prepareTest { viewModel, effects ->
        viewModel.onIntent(MeditationPrepareIntent.NavigateToMeditation)
        advanceTimeBy(15_000)
        runCurrent()

        assertEquals(listOf<MeditationPrepareEffect>(MeditationPrepareEffect.NavigateToMeditation), effects)
    }

    @Test
    fun `cancel stops the countdown`() = prepareTest { viewModel, effects ->
        viewModel.onIntent(MeditationPrepareIntent.NavigateBack)
        advanceTimeBy(15_000)
        runCurrent()

        assertEquals(listOf<MeditationPrepareEffect>(MeditationPrepareEffect.NavigateBack), effects)
    }
}
