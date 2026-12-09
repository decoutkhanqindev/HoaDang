package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state

import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue

data class InstrumentState(
    val instrument: InstrumentValue = InstrumentValue.MO,
    val todayCount: Int = 0,
    val allTimeCount: Int = 0,
    val goal: Int = 108,
    val isGoalReached: Boolean = false,
    val showResetConfirm: Boolean = false,
    val soundIdByInstrument: Map<String, String> = emptyMap(),
    val auto: InstrumentAutoState = InstrumentAutoState(),
    val sound: InstrumentSoundState = InstrumentSoundState(),
    val goalSheet: InstrumentGoalState = InstrumentGoalState(),
    val isIos: Boolean = false,
) {
    val soundId: String get() = soundIdByInstrument[instrument.id] ?: instrument.soundIds.first()
}

data class InstrumentAutoState(
    val isRunning: Boolean = false,
    val tempo: Int = 60,
)

data class InstrumentSoundState(
    val showSheet: Boolean = false,
    val sheetInstrument: InstrumentValue = InstrumentValue.MO,
    val selectedSoundId: String = "",
    val volume: Float = 0.7f,
    val isMuted: Boolean = false,
    val isPlayInSilentMode: Boolean = true,
)

data class InstrumentGoalState(
    val showSheet: Boolean = false,
    val selected: Int = 108,
    val isCustom: Boolean = false,
    val customText: String = "",
)
