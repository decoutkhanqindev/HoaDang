package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.ObserveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.SaveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.SetupSheetValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupIntent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MeditationSetupViewModelTest {
    private fun setupTest(
        repository: FakeMeditationSettingsRepository = FakeMeditationSettingsRepository(),
        sound: FakeSoundManager = FakeSoundManager(),
        block: suspend TestScope.(MeditationSetupViewModel, List<MeditationSetupEffect>) -> Unit,
    ) = viewModelTest(
        create = {
            MeditationSetupViewModel(
                observeMeditationSettingsUseCase = ObserveMeditationSettingsUseCase(repository),
                saveMeditationSettingsUseCase = SaveMeditationSettingsUseCase(repository),
                soundManager = sound,
            )
        },
        effects = { it.effect },
        block = block,
    )

    @Test
    fun `saved settings fill the screen`() {
        val repository = FakeMeditationSettingsRepository(defaultMeditationSettings(durationMinutes = 45, isIntervalEnabled = true, intervalMinutes = 10))
        setupTest(repository = repository) { viewModel, _ ->
            val state = viewModel.state.value
            assertEquals(45, state.durationMinutes)
            assertTrue(state.isIntervalEnabled)
            assertEquals(10, state.intervalMinutes)
            assertEquals(BellSoundValue.KHANH, state.endBell)
        }
    }

    @Test
    fun `F11-5 a session as long as the interval marks the interval as too long`() {
        val repository = FakeMeditationSettingsRepository(defaultMeditationSettings(isIntervalEnabled = true, intervalMinutes = 30))
        setupTest(repository = repository) { viewModel, _ ->
            viewModel.onIntent(MeditationSetupIntent.SelectDuration(30))
            runCurrent()

            assertTrue(viewModel.state.value.isIntervalTooLong)
            assertEquals(30, repository.state.value.durationMinutes)
        }
    }

    @Test
    fun `the duration sheet keeps the draft until it is confirmed`() {
        val repository = FakeMeditationSettingsRepository()
        setupTest(repository = repository) { viewModel, _ ->
            viewModel.onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.DURATION))
            viewModel.onIntent(MeditationSetupIntent.ChangeDraftDuration(63))
            runCurrent()
            assertEquals(20, repository.state.value.durationMinutes)
            assertEquals(60, viewModel.state.value.draftDurationMinutes)

            viewModel.onIntent(MeditationSetupIntent.ConfirmDuration)
            runCurrent()

            assertEquals(60, viewModel.state.value.durationMinutes)
            assertEquals(null, viewModel.state.value.sheet)
            assertEquals(60, repository.state.value.durationMinutes)
        }
    }

    @Test
    fun `choosing the interval bell plays it and goes back to the interval sheet`() {
        val sound = FakeSoundManager()
        val repository = FakeMeditationSettingsRepository()
        setupTest(repository = repository, sound = sound) { viewModel, _ ->
            viewModel.onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.INTERVAL_BELL))
            viewModel.onIntent(MeditationSetupIntent.SelectBell(SetupSheetValue.INTERVAL_BELL, BellSoundValue.TEMPLE.id))
            runCurrent()

            assertEquals(SetupSheetValue.INTERVAL, viewModel.state.value.sheet)
            assertEquals(listOf(BellSoundValue.TEMPLE.id), sound.played)
            assertEquals(BellSoundValue.TEMPLE.id, repository.state.value.intervalBellId)
        }
    }

    @Test
    fun `start goes to the countdown when preparing is on and straight in when it is off`() {
        setupTest { viewModel, effects ->
            viewModel.onIntent(MeditationSetupIntent.StartMeditation)
            viewModel.onIntent(MeditationSetupIntent.TogglePrepare(false))
            viewModel.onIntent(MeditationSetupIntent.StartMeditation)
            runCurrent()

            assertEquals(listOf(MeditationSetupEffect.NavigateToPrepare, MeditationSetupEffect.NavigateToMeditation), effects)
        }
    }
}
