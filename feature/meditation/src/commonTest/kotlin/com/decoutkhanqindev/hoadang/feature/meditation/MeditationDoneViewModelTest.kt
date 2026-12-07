package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.MeditationDoneViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneIntent
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class MeditationDoneViewModelTest {
    @Test
    fun `the done screen shows the session and the total for today`() = viewModelTest(
        create = {
            MeditationDoneViewModel(
                actualMinutes = 20,
                observeTodayPracticeUseCase = ObserveTodayPracticeUseCase(FakePracticeRepository(PracticeStats(0, 0, 0, 0, 35))),
                clock = SchedulerClock(instantAt("2026-12-08T06:50"), testScheduler),
                timeZone = { TimeZone.UTC },
            )
        },
        effects = { it.effect },
    ) { viewModel, effects ->
        assertEquals(20, viewModel.state.value.actualMinutes)
        assertEquals(35, viewModel.state.value.todayMinutes)

        viewModel.onIntent(MeditationDoneIntent.NavigateToPractice)
        runCurrent()

        assertEquals(listOf<MeditationDoneEffect>(MeditationDoneEffect.NavigateToPractice), effects)
    }
}
