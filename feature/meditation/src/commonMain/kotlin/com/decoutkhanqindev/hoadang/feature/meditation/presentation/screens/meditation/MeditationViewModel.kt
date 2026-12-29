package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.FinishMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.GetActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.ObserveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.SaveActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Clock

class MeditationViewModel(
    private val observeMeditationSettingsUseCase: ObserveMeditationSettingsUseCase,
    private val getActiveMeditationUseCase: GetActiveMeditationUseCase,
    private val saveActiveMeditationUseCase: SaveActiveMeditationUseCase,
    private val finishMeditationUseCase: FinishMeditationUseCase,
    private val bellManager: BellManager,
    private val soundManager: SoundManager,
    private val analytics: Analytics,
    private val clock: Clock,
) : BaseViewModel<MeditationState, MeditationIntent, MeditationEffect>(MeditationState()) {
    private var session: MeditationSession? = null
    private var settings: MeditationSettings? = null
    private var tickerJob: Job? = null
    private var lastElapsedSeconds = 0
    private var isVisible = false
    private var isFinishing = false

    init {
        viewModelScope.launch { load() }
    }

    override fun onIntent(intent: MeditationIntent) = when (intent) {
        is MeditationIntent.ChangeScreenVisibility -> changeScreenVisibility(intent.isVisible)
        MeditationIntent.PauseMeditation -> pauseMeditation()
        MeditationIntent.ResumeMeditation -> resumeMeditation()
        MeditationIntent.ShowEndConfirm -> showEndConfirm()
        MeditationIntent.DismissEndConfirm -> updateState { copy(showEndConfirm = false) }
        MeditationIntent.ConfirmEndMeditation -> confirmEndMeditation()
    }

    override fun onCleared() {
        bellManager.setSessionScreenVisible(false)
        super.onCleared()
    }

    private suspend fun load() {
        val loaded = suspendRunCatching { observeMeditationSettingsUseCase().first() }
            .onFailure { e -> log(tag).e(e) { "Read meditation settings failed" } }
            .getOrNull()
        if (loaded == null) {
            sendEffect(MeditationEffect.NavigateBack)
            return
        }
        settings = loaded
        soundManager.preload(listOf(loaded.startBellId, loaded.intervalBellId, loaded.endBellId))
        val active = getActiveMeditationUseCase()
            .onFailure { e -> log(tag).w(e) { "Read active meditation failed" } }
            .getOrNull()
        if (active != null && active.pausedAt == null && active.endAt() > clock.now()) scheduleBells(active, loaded)
        val current = active ?: startSession(loaded)
        session = current
        updateState {
            copy(
                isLoading = false,
                plannedSeconds = current.plannedSeconds,
                intervalMinutes = current.intervalMinutes(loaded),
                isPaused = current.pausedAt != null,
            )
        }
        syncTimes()
    }

    private suspend fun startSession(settings: MeditationSettings): MeditationSession {
        val created = MeditationSession(
            startedAt = clock.now(),
            plannedSeconds = settings.durationMinutes * SECONDS_PER_MINUTE,
            pausedAt = null,
            pausedTotalSeconds = 0,
        )
        saveActiveMeditationUseCase(created).onFailure { e -> log(tag).w(e) { "Save active meditation failed" } }
        scheduleBells(created, settings)
        soundManager.play(settings.startBellId, BELL_VOLUME)
        return created
    }

    private fun changeScreenVisibility(isVisible: Boolean) {
        this.isVisible = isVisible
        bellManager.setSessionScreenVisible(isVisible)
        if (isVisible) syncTimes() else tickerJob?.cancel()
    }

    private fun syncTimes() {
        val current = session ?: return
        val times = current.timesAt(clock.now())
        lastElapsedSeconds = times.elapsedSeconds
        updateState { copy(remainingSeconds = times.remainingSeconds, elapsedSeconds = times.elapsedSeconds) }
        when {
            current.pausedAt != null -> tickerJob?.cancel()
            times.remainingSeconds == 0 -> finish(durationSeconds = current.plannedSeconds, hasEndBell = false)
            isVisible -> startTicker()
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val current = session ?: break
                val offsetMillis = (clock.now() - current.startedAt).inWholeMilliseconds - current.pausedTotalSeconds * MILLIS_PER_SECOND
                delay(MILLIS_PER_SECOND - offsetMillis.mod(MILLIS_PER_SECOND))
                tick(current)
            }
        }
    }

    private fun tick(current: MeditationSession) {
        val times = current.timesAt(clock.now())
        val intervalMinutes = state.value.intervalMinutes
        val currentSettings = settings
        if (intervalMinutes != null && currentSettings != null &&
            hasCrossedIntervalMark(lastElapsedSeconds, times.elapsedSeconds, intervalMinutes * SECONDS_PER_MINUTE, current.plannedSeconds)
        ) {
            soundManager.play(currentSettings.intervalBellId, BELL_VOLUME)
        }
        lastElapsedSeconds = times.elapsedSeconds
        updateState { copy(remainingSeconds = times.remainingSeconds, elapsedSeconds = times.elapsedSeconds) }
        if (times.remainingSeconds == 0) finish(durationSeconds = current.plannedSeconds, hasEndBell = true)
    }

    private fun pauseMeditation() {
        val current = session ?: return
        if (current.pausedAt != null || isFinishing) return
        tickerJob?.cancel()
        val paused = current.copy(pausedAt = clock.now())
        session = paused
        val times = paused.timesAt(clock.now())
        updateState { copy(isPaused = true, remainingSeconds = times.remainingSeconds, elapsedSeconds = times.elapsedSeconds) }
        viewModelScope.launch {
            bellManager.cancelSessionBells()
            saveActiveMeditationUseCase(paused).onFailure { e -> log(tag).w(e) { "Save paused meditation failed" } }
        }
    }

    private fun resumeMeditation() {
        val current = session ?: return
        val pausedAt = current.pausedAt ?: return
        if (isFinishing) return
        val resumed = current.copy(
            pausedAt = null,
            pausedTotalSeconds = current.pausedTotalSeconds + ((clock.now() - pausedAt).inWholeMilliseconds + MILLIS_PER_SECOND / 2).div(MILLIS_PER_SECOND).toInt(),
        )
        session = resumed
        updateState { copy(isPaused = false) }
        syncTimes()
        viewModelScope.launch {
            saveActiveMeditationUseCase(resumed).onFailure { e -> log(tag).w(e) { "Save resumed meditation failed" } }
            settings?.let { scheduleBells(resumed, it) }
        }
    }

    private fun showEndConfirm() {
        if (!isFinishing) updateState { copy(showEndConfirm = true) }
    }

    private fun confirmEndMeditation() {
        val current = session ?: return
        updateState { copy(showEndConfirm = false) }
        finish(durationSeconds = current.timesAt(clock.now()).elapsedSeconds, hasEndBell = false)
    }

    private fun finish(durationSeconds: Int, hasEndBell: Boolean) {
        val current = session ?: return
        if (isFinishing) return
        isFinishing = true
        tickerJob?.cancel()
        if (hasEndBell) updateState { copy(isTimeUp = true) }
        analytics.track(
            EVENT_MEDITATION_END,
            mapOf(
                "planned_min" to current.plannedSeconds / SECONDS_PER_MINUTE,
                "actual_min" to durationSeconds / SECONDS_PER_MINUTE,
                "completed" to (durationSeconds >= current.plannedSeconds),
            ),
        )
        viewModelScope.launch {
            bellManager.cancelSessionBells()
            finishMeditationUseCase(current.startedAt, durationSeconds)
                .onFailure { e -> log(tag).e(e) { "Finish meditation failed" } }
            if (hasEndBell) {
                delay(EMBER_OUT_MILLIS)
                settings?.let { soundManager.play(it.endBellId, BELL_VOLUME) }
            }
            sendEffect(MeditationEffect.NavigateToDone(durationSeconds / SECONDS_PER_MINUTE))
        }
    }

    private suspend fun scheduleBells(current: MeditationSession, settings: MeditationSettings) {
        bellManager.scheduleSessionBells(
            endAt = current.endAt(),
            durationMinutes = current.plannedSeconds / SECONDS_PER_MINUTE,
            intervalMinutes = current.intervalMinutes(settings),
            intervalBellId = settings.intervalBellId,
            endBellId = settings.endBellId,
        )
    }

    companion object {
        const val SECONDS_PER_MINUTE = MeditationState.SECONDS_PER_MINUTE
        const val MILLIS_PER_SECOND = 1_000L
        const val BELL_VOLUME = 1f
        const val EMBER_OUT_MILLIS = 1_200L
        const val EVENT_MEDITATION_END = "meditation_end"
    }
}
