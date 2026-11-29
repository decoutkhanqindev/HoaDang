package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class PracticePrefs(
    val instrument: String = "mo",
    val soundIdByInstrument: Map<String, String> = mapOf("mo" to "mo_small", "bell" to "bell_small", "khanh" to "khanh"),
    val volume: Float = 0.7f,
    val isMuted: Boolean = false,
    val isPlayInSilentMode: Boolean = true,
    val goal: Int = 108,
    val autoTempo: Int = 60,
    val todayCount: Int = 0,
    val todayDate: LocalDate? = null,
    val allTimeCount: Int = 0,
    val beadsPerRound: Int = 108,
    val isBeadHapticEnabled: Boolean = true,
    val isBeadSoundEnabled: Boolean = false,
    val isRoundBellEnabled: Boolean = true,
    val malaVolume: Float = 0.6f,
    val isKeepScreenOn: Boolean = true,
    val isAntiMistouchEnabled: Boolean = true,
    val phraseId: String = "a_di_da",
    val customPhrase: String = "",
    val currentBead: Int = 0,
    val currentRound: Int = 1,
    val isMalaInProgress: Boolean = false
) {
    companion object {
        val DEFAULT = PracticePrefs()
    }
}
