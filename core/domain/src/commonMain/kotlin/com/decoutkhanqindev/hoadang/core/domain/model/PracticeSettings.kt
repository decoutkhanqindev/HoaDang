package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class InstrumentSettings(
    val instrument: String,
    val soundIdByInstrument: Map<String, String>,
    val volume: Float,
    val isMuted: Boolean,
    val isPlayInSilentMode: Boolean,
    val goal: Int,
    val autoTempo: Int,
)

data class StrikeCount(
    val date: LocalDate?,
    val today: Int,
    val allTime: Int,
)

data class MalaSettings(
    val beadsPerRound: Int,
    val isBeadHapticEnabled: Boolean,
    val isBeadSoundEnabled: Boolean,
    val isRoundBellEnabled: Boolean,
    val volume: Float,
    val isKeepScreenOn: Boolean,
    val isAntiMistouchEnabled: Boolean,
    val phraseId: String,
    val customPhrase: String,
)

data class MalaProgress(
    val bead: Int,
    val round: Int,
    val isInProgress: Boolean,
)

data class PracticeSettings(
    val instrument: InstrumentSettings,
    val strikes: StrikeCount,
    val mala: MalaSettings,
    val malaProgress: MalaProgress,
)
