package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.MalaSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.GetChantPhrasesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.RecordPracticeSessionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveMalaProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveMalaSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.mala.toPhraseOptionUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaPhrase
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaSettingsState
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class MalaViewModel(
    private val observePracticeSettingsUseCase: ObservePracticeSettingsUseCase,
    private val observeTodayPracticeUseCase: ObserveTodayPracticeUseCase,
    private val getChantPhrasesUseCase: GetChantPhrasesUseCase,
    private val saveMalaSettingsUseCase: SaveMalaSettingsUseCase,
    private val saveMalaProgressUseCase: SaveMalaProgressUseCase,
    private val recordPracticeSessionUseCase: RecordPracticeSessionUseCase,
    private val screenAwakeManager: ScreenAwakeManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : BaseViewModel<MalaState, MalaIntent, MalaEffect>(MalaState()) {
    private var lastCount: TimeMark? = null
    private var runningSince: TimeMark? = null
    private var unrecorded: Duration = Duration.ZERO
    private var sessionTime: Duration = Duration.ZERO
    private var unrecordedBeads = 0
    private var stats = PracticeStats(0, 0, 0, 0, 0)
    private var tickerJob: Job? = null
    private var isLeaving = false

    init {
        load()
    }

    override fun onIntent(intent: MalaIntent) = when (intent) {
        is MalaIntent.Bead.Count -> count(intent.isSwipe)
        is MalaIntent.Session -> onSessionIntent(intent)
        is MalaIntent.Settings -> onSettingsIntent(intent)
        is MalaIntent.Phrase -> onPhraseIntent(intent)
        MalaIntent.NavigateBack -> navigateBack()
    }

    private fun onSessionIntent(intent: MalaIntent.Session) = when (intent) {
        MalaIntent.Session.Pause, MalaIntent.Session.PauseForBackground -> pause()
        MalaIntent.Session.Resume -> resume()
        MalaIntent.Session.EndSession -> endSession()
        MalaIntent.Session.RequestReset ->
            if (beadsInString() > RESET_CONFIRM_BEADS) updateState { copy(showResetConfirm = true) } else resetString()
        MalaIntent.Session.ConfirmReset -> resetString()
        MalaIntent.Session.DismissReset -> updateState { copy(showResetConfirm = false) }
    }

    private fun onSettingsIntent(intent: MalaIntent.Settings) = when (intent) {
        MalaIntent.Settings.ShowSettingsSheet -> updateState { copy(settings = settings.copy(showSheet = true)) }
        MalaIntent.Settings.DismissSettingsSheet -> updateState { copy(settings = settings.copy(showSheet = false, pendingBeadsPerRound = null)) }
        is MalaIntent.Settings.SelectBeadsPerRound -> selectBeadsPerRound(intent.beads)
        MalaIntent.Settings.ConfirmBeadsPerRound -> state.value.settings.pendingBeadsPerRound?.let(::applyBeadsPerRound) ?: Unit
        MalaIntent.Settings.DismissBeadsPerRound -> updateState { copy(settings = settings.copy(pendingBeadsPerRound = null)) }
        is MalaIntent.Settings.ToggleBeadHaptic -> changeSettings { copy(isBeadHapticEnabled = intent.isEnabled) }
        is MalaIntent.Settings.ToggleBeadSound -> changeSettings { copy(isBeadSoundEnabled = intent.isEnabled) }
        is MalaIntent.Settings.ToggleRoundBell -> changeSettings { copy(isRoundBellEnabled = intent.isEnabled) }
        is MalaIntent.Settings.ChangeVolume -> changeSettings { copy(volume = intent.volume.coerceIn(0f, 1f)) }
        is MalaIntent.Settings.ToggleKeepScreenOn -> {
            changeSettings { copy(isKeepScreenOn = intent.isEnabled) }
            updateKeepAwake()
        }
        is MalaIntent.Settings.ToggleAntiMistouch -> changeSettings { copy(isAntiMistouchEnabled = intent.isEnabled) }
    }

    private fun onPhraseIntent(intent: MalaIntent.Phrase) = when (intent) {
        MalaIntent.Phrase.ShowPhraseSheet -> updateState {
            copy(phrase = phrase.copy(showSheet = true, draftId = phrase.phraseId, draftCustom = phrase.customPhrase))
        }
        MalaIntent.Phrase.DismissPhraseSheet -> updateState { copy(phrase = phrase.copy(showSheet = false)) }
        is MalaIntent.Phrase.SelectPhrase -> selectPhrase(intent.phraseId)
        is MalaIntent.Phrase.ChangeCustomPhrase -> updateState {
            copy(phrase = phrase.copy(draftCustom = intent.text.take(MalaPhrase.MAX_LENGTH)))
        }
        MalaIntent.Phrase.ConfirmPhrase -> confirmPhrase()
    }

    private fun load() {
        viewModelScope.launch {
            val phrases = getChantPhrasesUseCase()
                .onFailure { e -> log(tag).w(e) { "Read chant phrases failed" } }
                .getOrNull()
                .orEmpty()
                .map { it.toPhraseOptionUiModel() }
            suspendRunCatching { observePracticeSettingsUseCase().first() }
                .onSuccess { saved ->
                    val mala = saved.mala
                    val progress = saved.malaProgress
                    val isPaused = progress.isInProgress
                    updateState {
                        copy(
                            isLoading = false,
                            bead = if (isPaused) progress.bead else 0,
                            round = if (isPaused) progress.round.coerceAtLeast(1) else 1,
                            beadsPerRound = mala.beadsPerRound,
                            isRoundComplete = isPaused && progress.bead >= mala.beadsPerRound,
                            isPaused = isPaused,
                            settings = settings.copy(
                                isBeadHapticEnabled = mala.isBeadHapticEnabled,
                                isBeadSoundEnabled = mala.isBeadSoundEnabled,
                                isRoundBellEnabled = mala.isRoundBellEnabled,
                                volume = mala.volume,
                                isKeepScreenOn = mala.isKeepScreenOn,
                                isAntiMistouchEnabled = mala.isAntiMistouchEnabled,
                            ),
                            phrase = phrase.copy(
                                phraseId = mala.phraseId,
                                customPhrase = mala.customPhrase,
                                options = phrases,
                                phraseText = phraseText(mala.phraseId, mala.customPhrase, phrases.associate { it.id to it.text }),
                            ),
                        )
                    }
                    if (!isPaused) startTiming()
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read mala settings failed" }
                    updateState { copy(isLoading = false) }
                }
            observeTodayPracticeUseCase(clock.now().toLocalDateTime(timeZone()).date).collectCatching(
                block = { today ->
                    stats = today
                    refreshTotals()
                },
                catch = { e -> log(tag).w(e) { "Observe today practice failed" } },
            )
        }
    }

    private fun count(isSwipe: Boolean) {
        val current = state.value
        if (current.isPaused || current.isLoading) return
        val previous = lastCount
        if (current.settings.isAntiMistouchEnabled && previous != null && previous.elapsedNow() < ANTI_MISTOUCH_WINDOW) return
        lastCount = timeSource.markNow()
        if (runningSince == null) startTiming()
        val (bead, round) = if (current.isRoundComplete) 1 to current.round + 1 else current.bead + 1 to current.round
        val isRoundEnd = bead >= current.beadsPerRound
        unrecordedBeads++
        updateState { copy(bead = bead, round = round, isRoundComplete = isRoundEnd) }
        refreshTotals()
        sendEffect(MalaEffect.PlayBeadFeedback(isRoundEnd, isSwipe))
        saveProgress(isInProgress = true)
    }

    private fun pause() {
        if (state.value.isPaused) return
        stopTiming()
        updateState { copy(isPaused = true) }
        updateKeepAwake()
        recordSession()
        saveProgress(isInProgress = beadsInString() > 0)
    }

    private fun resume() {
        if (!state.value.isPaused) return
        updateState { copy(isPaused = false) }
        startTiming()
        updateKeepAwake()
    }

    private fun endSession() {
        if (isLeaving) return
        isLeaving = true
        stopTiming()
        updateKeepAwake(isEnabled = false)
        viewModelScope.launch {
            recordSession()?.join()
            saveMalaProgressUseCase(MalaProgress(bead = 0, round = 1, isInProgress = false))
                .onFailure { e -> log(tag).w(e) { "Save mala progress failed" } }
            sendEffect(MalaEffect.NavigateBack)
        }
    }

    private fun navigateBack() {
        if (isLeaving) return
        isLeaving = true
        pause()
        sendEffect(MalaEffect.NavigateBack)
    }

    private fun resetString() {
        updateState { copy(bead = 0, round = 1, isRoundComplete = false, showResetConfirm = false) }
        saveProgress(isInProgress = false)
    }

    private fun selectBeadsPerRound(beads: Int) {
        if (beads == state.value.beadsPerRound) return
        if (beadsInString() > 0) {
            updateState { copy(settings = settings.copy(pendingBeadsPerRound = beads)) }
        } else {
            applyBeadsPerRound(beads)
        }
    }

    private fun applyBeadsPerRound(beads: Int) {
        updateState {
            copy(beadsPerRound = beads, bead = 0, round = 1, isRoundComplete = false, settings = settings.copy(pendingBeadsPerRound = null))
        }
        saveSettings()
        saveProgress(isInProgress = false)
    }

    private fun changeSettings(transform: MalaSettingsState.() -> MalaSettingsState) {
        updateState { copy(settings = settings.transform()) }
        saveSettings()
    }

    private fun selectPhrase(phraseId: String) {
        updateState { copy(phrase = phrase.copy(draftId = phraseId)) }
        if (phraseId != MalaPhrase.CUSTOM) confirmPhrase()
    }

    private fun confirmPhrase() {
        val phrase = state.value.phrase
        if (!phrase.canConfirm) return
        updateState {
            copy(
                phrase = this.phrase.copy(
                    showSheet = false,
                    phraseId = phrase.draftId,
                    customPhrase = phrase.draftCustom.trim(),
                    phraseText = phraseText(phrase.draftId, phrase.draftCustom.trim(), phrase.options.associate { it.id to it.text }),
                ),
            )
        }
        saveSettings()
    }

    private fun startTiming() {
        runningSince = timeSource.markNow()
        updateKeepAwake()
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(1.minutes)
                refreshTotals()
            }
        }
    }

    private fun stopTiming() {
        val since = runningSince ?: return
        val elapsed = since.elapsedNow()
        sessionTime += elapsed
        unrecorded += elapsed
        runningSince = null
        tickerJob?.cancel()
        refreshTotals()
    }

    private fun refreshTotals() {
        val running = runningSince?.elapsedNow() ?: Duration.ZERO
        updateState {
            copy(
                todayBeads = stats.beadCount + unrecordedBeads,
                sessionMinutes = (sessionTime + running).inWholeMinutes.toInt(),
                todayMinutes = stats.malaMinutes + (unrecorded + running).inWholeMinutes.toInt(),
            )
        }
    }

    private fun recordSession(): Job? {
        val beads = unrecordedBeads
        val duration = unrecorded
        if (beads == 0 && duration == Duration.ZERO) return null
        unrecordedBeads = 0
        unrecorded = Duration.ZERO
        if (beads > 0) {
            analytics.track(
                EVENT_MO_SESSION_END,
                mapOf("tool" to TOOL_MALA, "taps" to beads, "duration_s" to duration.inWholeSeconds.toInt(), "auto" to false),
            )
        }
        val now = clock.now()
        return viewModelScope.launchNonCancellable {
            recordPracticeSessionUseCase(
                PracticeSession(
                    id = 0,
                    type = PracticeType.MALA,
                    startedAt = now - duration,
                    durationSeconds = duration.inWholeSeconds.toInt(),
                    count = beads,
                ),
            ).onFailure { e -> log(tag).w(e) { "Record mala session failed" } }
        }
    }

    private fun saveProgress(isInProgress: Boolean) {
        val current = state.value
        viewModelScope.launchNonCancellable {
            saveMalaProgressUseCase(MalaProgress(bead = current.bead, round = current.round, isInProgress = isInProgress))
                .onFailure { e -> log(tag).w(e) { "Save mala progress failed" } }
        }
    }

    private fun saveSettings() {
        val current = state.value
        viewModelScope.launch {
            saveMalaSettingsUseCase(
                MalaSettings(
                    beadsPerRound = current.beadsPerRound,
                    isBeadHapticEnabled = current.settings.isBeadHapticEnabled,
                    isBeadSoundEnabled = current.settings.isBeadSoundEnabled,
                    isRoundBellEnabled = current.settings.isRoundBellEnabled,
                    volume = current.settings.volume,
                    isKeepScreenOn = current.settings.isKeepScreenOn,
                    isAntiMistouchEnabled = current.settings.isAntiMistouchEnabled,
                    phraseId = current.phrase.phraseId,
                    customPhrase = current.phrase.customPhrase,
                ),
            ).onFailure { e -> log(tag).w(e) { "Save mala settings failed" } }
        }
    }

    private fun updateKeepAwake(isEnabled: Boolean = !state.value.isPaused && state.value.settings.isKeepScreenOn) {
        screenAwakeManager.setKeepAwake(AWAKE_OWNER, isEnabled)
    }

    private fun beadsInString(): Int {
        val current = state.value
        return (current.round - 1) * current.beadsPerRound + current.bead
    }

    private fun phraseText(phraseId: String, customPhrase: String, presets: Map<String, String>): String? = when (phraseId) {
        MalaPhrase.NONE -> null
        MalaPhrase.CUSTOM -> customPhrase.takeIf { it.isNotBlank() }
        else -> presets[phraseId]
    }

    override fun onCleared() {
        screenAwakeManager.setKeepAwake(AWAKE_OWNER, isEnabled = false)
        super.onCleared()
    }

    companion object {
        val BEADS_PER_ROUND_OPTIONS = listOf(18, 27, 54, 108)
        val ANTI_MISTOUCH_WINDOW = 300.milliseconds
        const val RESET_CONFIRM_BEADS = 10
        const val ANNOUNCE_EVERY = 10
        const val BEAD_SOUND = "bead"
        const val ROUND_BELL_SOUND = "bell_small"
        val SOUND_IDS = listOf(BEAD_SOUND, ROUND_BELL_SOUND)
        const val AWAKE_OWNER = "mala"
        const val EVENT_MO_SESSION_END = "mo_session_end"
        const val TOOL_MALA = "mala"
    }
}
