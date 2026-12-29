package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.common.untilMidnight
import com.decoutkhanqindev.hoadang.core.domain.model.InstrumentSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.RecordPracticeSessionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveInstrumentSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveStrikeCountUseCase
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

class InstrumentViewModel(
    private val observePracticeSettingsUseCase: ObservePracticeSettingsUseCase,
    private val saveInstrumentSettingsUseCase: SaveInstrumentSettingsUseCase,
    private val saveStrikeCountUseCase: SaveStrikeCountUseCase,
    private val recordPracticeSessionUseCase: RecordPracticeSessionUseCase,
    private val soundManager: SoundManager,
    private val screenAwakeManager: ScreenAwakeManager,
    appInfoManager: AppInfoManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<InstrumentState, InstrumentIntent, InstrumentEffect>(InstrumentState(isIos = appInfoManager.isIos)) {
    private var today: LocalDate = currentDate()
    private var hasNotifiedGoal = false
    private var sessionStart: Instant = clock.now()
    private var sessionCount = 0
    private var hasAutoStrike = false
    private var autoJob: Job? = null
    private var isLeaving = false
    private var countSaveJob: Job? = null
    private var settingsSaveJob: Job? = null

    init {
        load()
        runClock()
    }

    override fun onIntent(intent: InstrumentIntent) = when (intent) {
        is InstrumentIntent.Strike -> onStrikeIntent(intent)
        is InstrumentIntent.Auto -> onAutoIntent(intent)
        is InstrumentIntent.Sound -> onSoundIntent(intent)
        is InstrumentIntent.Goal -> onGoalIntent(intent)
        InstrumentIntent.NavigateBack -> navigateBack()
    }

    private fun onStrikeIntent(intent: InstrumentIntent.Strike) = when (intent) {
        InstrumentIntent.Strike.Strike -> strike()
        is InstrumentIntent.Strike.SelectInstrument -> selectInstrument(intent.instrument)
        InstrumentIntent.Strike.RequestReset ->
            if (state.value.todayCount > RESET_CONFIRM_COUNT) updateState { copy(showResetConfirm = true) } else resetToday()
        InstrumentIntent.Strike.ConfirmReset -> resetToday()
        InstrumentIntent.Strike.DismissReset -> updateState { copy(showResetConfirm = false) }
        InstrumentIntent.Strike.ContinueAfterGoal -> updateState { copy(isGoalReached = false) }
        InstrumentIntent.Strike.TickClock -> tickClock()
    }

    private fun onAutoIntent(intent: InstrumentIntent.Auto) = when (intent) {
        InstrumentIntent.Auto.StartAuto -> startAuto()
        InstrumentIntent.Auto.StopAuto -> stopAuto()
        InstrumentIntent.Auto.PauseForBackground -> {
            stopAuto()
            recordSession()
            Unit
        }
        is InstrumentIntent.Auto.ChangeTempo -> {
            val tempo = (intent.bpm / TEMPO_STEP * TEMPO_STEP).coerceIn(MIN_TEMPO, MAX_TEMPO)
            updateState { copy(auto = auto.copy(tempo = tempo)) }
            saveSettings()
        }
    }

    private fun onSoundIntent(intent: InstrumentIntent.Sound) = when (intent) {
        InstrumentIntent.Sound.ShowSoundSheet -> updateState {
            copy(sound = sound.copy(showSheet = true, sheetInstrument = instrument, selectedSoundId = soundId))
        }
        InstrumentIntent.Sound.DismissSoundSheet -> updateState { copy(sound = sound.copy(showSheet = false)) }
        is InstrumentIntent.Sound.SelectSheetInstrument -> updateState {
            copy(
                sound = sound.copy(
                    sheetInstrument = intent.instrument,
                    selectedSoundId = soundIdByInstrument[intent.instrument.id] ?: intent.instrument.soundIds.first(),
                ),
            )
        }
        is InstrumentIntent.Sound.SelectSound -> selectSound(intent.soundId)
        is InstrumentIntent.Sound.PreviewSound -> sendEffect(InstrumentEffect.PreviewSound(intent.soundId))
        is InstrumentIntent.Sound.ChangeVolume -> {
            updateState { copy(sound = sound.copy(volume = intent.volume.coerceIn(0f, 1f))) }
            saveSettings()
        }
        is InstrumentIntent.Sound.ToggleMute -> {
            updateState { copy(sound = sound.copy(isMuted = intent.isMuted)) }
            saveSettings()
        }
        is InstrumentIntent.Sound.TogglePlayInSilentMode -> {
            updateState { copy(sound = sound.copy(isPlayInSilentMode = intent.isEnabled)) }
            soundManager.setPlayInSilentMode(intent.isEnabled)
            saveSettings()
        }
    }

    private fun onGoalIntent(intent: InstrumentIntent.Goal) = when (intent) {
        InstrumentIntent.Goal.ShowGoalSheet -> {
            val goal = state.value.goal
            val isCustom = goal !in GOAL_PRESETS
            updateState {
                copy(goalSheet = goalSheet.copy(showSheet = true, selected = goal, isCustom = isCustom, customText = if (isCustom) goal.toString() else ""))
            }
        }
        InstrumentIntent.Goal.DismissGoalSheet -> updateState { copy(goalSheet = goalSheet.copy(showSheet = false)) }
        is InstrumentIntent.Goal.SelectGoal -> updateState { copy(goalSheet = goalSheet.copy(selected = intent.goal, isCustom = false)) }
        InstrumentIntent.Goal.SelectCustomGoal -> updateState { copy(goalSheet = goalSheet.copy(isCustom = true)) }
        is InstrumentIntent.Goal.ChangeCustomGoal -> updateState {
            copy(goalSheet = goalSheet.copy(customText = intent.text.filter { it.isDigit() }.take(MAX_GOAL_DIGITS)))
        }
        InstrumentIntent.Goal.ConfirmGoal -> confirmGoal()
    }

    private fun load() {
        viewModelScope.launch {
            suspendRunCatching { observePracticeSettingsUseCase().first() }
                .onSuccess { settings ->
                    val instrument = settings.instrument
                    val strikes = settings.strikes
                    val savedToday = strikes.today.takeIf { strikes.date == today } ?: 0
                    hasNotifiedGoal = savedToday + state.value.todayCount >= instrument.goal
                    updateState {
                        copy(
                            instrument = InstrumentValue.of(instrument.instrument),
                            todayCount = savedToday + todayCount,
                            allTimeCount = strikes.allTime + allTimeCount,
                            goal = instrument.goal,
                            soundIdByInstrument = instrument.soundIdByInstrument,
                            auto = auto.copy(tempo = instrument.autoTempo),
                            sound = sound.copy(
                                volume = instrument.volume,
                                isMuted = instrument.isMuted,
                                isPlayInSilentMode = instrument.isPlayInSilentMode,
                            ),
                        )
                    }
                    soundManager.setPlayInSilentMode(instrument.isPlayInSilentMode)
                    soundManager.preload(InstrumentValue.entries.flatMap { it.soundIds })
                }
                .onFailure { e -> log(tag).w(e) { "Read practice settings failed" } }
        }
    }

    private fun strike() {
        sessionCount++
        if (state.value.auto.isRunning) hasAutoStrike = true
        updateState { copy(todayCount = todayCount + 1, allTimeCount = allTimeCount + 1) }
        val current = state.value
        if (!hasNotifiedGoal && current.todayCount >= current.goal) {
            hasNotifiedGoal = true
            updateState { copy(isGoalReached = true) }
            sendEffect(InstrumentEffect.PlayGoalHaptic)
        }
        saveCount()
    }

    private fun selectInstrument(instrument: InstrumentValue) {
        if (instrument == state.value.instrument) return
        recordSession()
        updateState { copy(instrument = instrument) }
        saveSettings()
    }

    private fun resetToday() {
        hasNotifiedGoal = false
        updateState { copy(todayCount = 0, isGoalReached = false, showResetConfirm = false) }
        saveCount()
    }

    private fun tickClock() {
        val date = currentDate()
        if (date == today) return
        today = date
        hasNotifiedGoal = false
        updateState { copy(todayCount = 0, isGoalReached = false) }
        saveCount()
    }

    private fun startAuto() {
        if (state.value.auto.isRunning) return
        updateState { copy(auto = auto.copy(isRunning = true)) }
        screenAwakeManager.setKeepAwake(AWAKE_OWNER, isEnabled = true)
        autoJob = viewModelScope.launch {
            while (true) {
                delay(MILLIS_PER_MINUTE / state.value.auto.tempo)
                sendEffect(InstrumentEffect.AutoBeat)
            }
        }
    }

    private fun stopAuto() {
        autoJob?.cancel()
        autoJob = null
        if (state.value.auto.isRunning) updateState { copy(auto = auto.copy(isRunning = false)) }
        screenAwakeManager.setKeepAwake(AWAKE_OWNER, isEnabled = false)
    }

    private fun selectSound(soundId: String) {
        val sheetInstrument = state.value.sound.sheetInstrument
        updateState {
            copy(
                soundIdByInstrument = soundIdByInstrument + (sheetInstrument.id to soundId),
                sound = sound.copy(selectedSoundId = soundId),
            )
        }
        sendEffect(InstrumentEffect.PreviewSound(soundId))
        saveSettings()
    }

    private fun confirmGoal() {
        val sheet = state.value.goalSheet
        val goal = if (sheet.isCustom) sheet.customText.toIntOrNull() else sheet.selected
        if (goal == null || goal !in MIN_GOAL..MAX_GOAL) return
        hasNotifiedGoal = state.value.todayCount >= goal
        updateState { copy(goal = goal, isGoalReached = false, goalSheet = goalSheet.copy(showSheet = false)) }
        saveSettings()
    }

    private fun navigateBack() {
        if (isLeaving) return
        isLeaving = true
        stopAuto()
        viewModelScope.launch {
            recordSession()?.join()
            sendEffect(InstrumentEffect.NavigateBack)
        }
    }

    private fun recordSession(): Job? {
        val count = sessionCount
        if (count == 0) return null
        val start = sessionStart
        val instrument = state.value.instrument
        val now = clock.now()
        val durationSeconds = (now - start).inWholeSeconds.toInt()
        analytics.track(
            EVENT_MO_SESSION_END,
            mapOf("tool" to instrument.id, "taps" to count, "duration_s" to durationSeconds, "auto" to hasAutoStrike),
        )
        sessionCount = 0
        sessionStart = now
        hasAutoStrike = false
        return viewModelScope.launch {
            recordPracticeSessionUseCase(
                PracticeSession(id = 0, type = instrument.practiceType, startedAt = start, durationSeconds = durationSeconds, count = count),
            ).onFailure { e -> log(tag).w(e) { "Record strike session failed" } }
        }
    }

    private fun saveCount() {
        countSaveJob?.cancel()
        countSaveJob = viewModelScope.launch {
            delay(SAVE_DELAY_MILLIS)
            val current = state.value
            saveStrikeCountUseCase(StrikeCount(date = today, today = current.todayCount, allTime = current.allTimeCount))
                .onFailure { e -> log(tag).w(e) { "Save strike count failed" } }
        }
    }

    private fun saveSettings() {
        settingsSaveJob?.cancel()
        settingsSaveJob = viewModelScope.launch {
            delay(SAVE_DELAY_MILLIS)
            val current = state.value
            saveInstrumentSettingsUseCase(
                InstrumentSettings(
                    instrument = current.instrument.id,
                    soundIdByInstrument = current.soundIdByInstrument,
                    volume = current.sound.volume,
                    isMuted = current.sound.isMuted,
                    isPlayInSilentMode = current.sound.isPlayInSilentMode,
                    goal = current.goal,
                    autoTempo = current.auto.tempo,
                ),
            ).onFailure { e -> log(tag).w(e) { "Save instrument settings failed" } }
        }
    }

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(clock.untilMidnight(timeZone()))
                tickClock()
            }
        }
    }

    private fun currentDate(): LocalDate = clock.now().toLocalDateTime(timeZone()).date

    override fun onCleared() {
        screenAwakeManager.setKeepAwake(AWAKE_OWNER, isEnabled = false)
        super.onCleared()
    }

    companion object {
        val GOAL_PRESETS = listOf(21, 54, 108, 1080)
        const val MIN_GOAL = 1
        const val MAX_GOAL = 9999
        const val MAX_GOAL_DIGITS = 4
        const val MIN_TEMPO = 30
        const val MAX_TEMPO = 180
        const val TEMPO_STEP = 5
        const val RESET_CONFIRM_COUNT = 10
        const val SAVE_DELAY_MILLIS = 300L
        const val MILLIS_PER_MINUTE = 60_000L
        const val AWAKE_OWNER = "instrument"
        const val EVENT_MO_SESSION_END = "mo_session_end"
        const val MAX_DOTS = 108
        const val ANNOUNCE_EVERY = 10
    }
}
