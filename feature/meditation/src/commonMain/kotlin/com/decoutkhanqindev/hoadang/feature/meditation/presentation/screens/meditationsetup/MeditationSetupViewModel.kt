package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.ObserveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.SaveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.SetupSheetValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MeditationSetupViewModel(
    private val observeMeditationSettingsUseCase: ObserveMeditationSettingsUseCase,
    private val saveMeditationSettingsUseCase: SaveMeditationSettingsUseCase,
    private val soundManager: SoundManager,
) : BaseViewModel<MeditationSetupState, MeditationSetupIntent, MeditationSetupEffect>(MeditationSetupState()) {
    private var isLoaded = false

    init {
        load()
    }

    override fun onIntent(intent: MeditationSetupIntent) = when (intent) {
        is MeditationSetupIntent.SelectDuration -> changeSettings { copy(durationMinutes = clampDuration(intent.minutes)) }
        is MeditationSetupIntent.ShowSheet -> updateState { copy(sheet = intent.sheet, draftDurationMinutes = durationMinutes) }
        MeditationSetupIntent.DismissSheet -> updateState { copy(sheet = dismissedSheet(sheet)) }
        is MeditationSetupIntent.ChangeDraftDuration -> updateState { copy(draftDurationMinutes = clampDuration(intent.minutes)) }
        MeditationSetupIntent.ConfirmDuration -> changeSettings { copy(durationMinutes = draftDurationMinutes, sheet = null) }
        is MeditationSetupIntent.SelectBell -> selectBell(intent.slot, intent.soundId)
        is MeditationSetupIntent.PreviewBell -> soundManager.play(intent.soundId, PREVIEW_VOLUME)
        is MeditationSetupIntent.ToggleInterval -> changeSettings { copy(isIntervalEnabled = intent.isEnabled) }
        is MeditationSetupIntent.SelectInterval -> changeSettings { copy(intervalMinutes = intent.minutes) }
        is MeditationSetupIntent.TogglePrepare -> changeSettings { copy(isPrepareEnabled = intent.isEnabled) }
        MeditationSetupIntent.StartMeditation -> startMeditation()
        MeditationSetupIntent.NavigateBack -> sendEffect(MeditationSetupEffect.NavigateBack)
    }

    private fun load() {
        soundManager.preload(BellSoundValue.entries.map { it.id })
        viewModelScope.launch {
            suspendRunCatching { observeMeditationSettingsUseCase().first() }
                .onSuccess { settings ->
                    if (!isLoaded) {
                        updateState {
                            copy(
                                durationMinutes = clampDuration(settings.durationMinutes),
                                startBell = BellSoundValue.of(settings.startBellId),
                                isIntervalEnabled = settings.isIntervalEnabled,
                                intervalMinutes = settings.intervalMinutes,
                                intervalBell = BellSoundValue.of(settings.intervalBellId),
                                endBell = BellSoundValue.of(settings.endBellId),
                                isPrepareEnabled = settings.isPrepareEnabled,
                            )
                        }
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Read meditation settings failed" } }
            isLoaded = true
        }
    }

    private fun selectBell(slot: SetupSheetValue, soundId: String) {
        val bell = BellSoundValue.of(soundId)
        val sheet = dismissedSheet(slot)
        when (slot) {
            SetupSheetValue.START_BELL -> changeSettings { copy(startBell = bell, sheet = sheet) }
            SetupSheetValue.INTERVAL_BELL -> changeSettings { copy(intervalBell = bell, sheet = sheet) }
            SetupSheetValue.END_BELL -> changeSettings { copy(endBell = bell, sheet = sheet) }
            SetupSheetValue.DURATION, SetupSheetValue.INTERVAL -> return
        }
        soundManager.play(bell.id, PREVIEW_VOLUME)
    }

    private fun startMeditation() {
        updateState { copy(sheet = null) }
        sendEffect(if (state.value.isPrepareEnabled) MeditationSetupEffect.NavigateToPrepare else MeditationSetupEffect.NavigateToMeditation)
    }

    private fun changeSettings(block: MeditationSetupState.() -> MeditationSetupState) {
        isLoaded = true
        updateState(block)
        val current = state.value
        viewModelScope.launch {
            saveMeditationSettingsUseCase(
                MeditationSettings(
                    durationMinutes = current.durationMinutes,
                    startBellId = current.startBell.id,
                    isIntervalEnabled = current.isIntervalEnabled,
                    intervalMinutes = current.intervalMinutes,
                    intervalBellId = current.intervalBell.id,
                    endBellId = current.endBell.id,
                    isPrepareEnabled = current.isPrepareEnabled,
                ),
            ).onFailure { e -> log(tag).w(e) { "Save meditation settings failed" } }
        }
    }

    private fun dismissedSheet(sheet: SetupSheetValue?): SetupSheetValue? =
        if (sheet == SetupSheetValue.INTERVAL_BELL) SetupSheetValue.INTERVAL else null

    private fun clampDuration(minutes: Int): Int =
        (minutes / DURATION_STEP * DURATION_STEP).coerceIn(MIN_DURATION, MAX_DURATION)

    companion object {
        const val MIN_DURATION = 5
        const val MAX_DURATION = 120
        const val DURATION_STEP = 5
        const val PREVIEW_VOLUME = 1f
        val QUICK_DURATIONS = listOf(10, 15, 20, 30, 45)
        val SHEET_DURATIONS = listOf(10, 15, 20, 30, 45, 60, 90, 120)
        val INTERVAL_OPTIONS = listOf(5, 10, 15, 20, 30)
    }
}
