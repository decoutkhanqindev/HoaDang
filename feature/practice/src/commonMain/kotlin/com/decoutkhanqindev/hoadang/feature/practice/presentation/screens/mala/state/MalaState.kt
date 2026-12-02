package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state

import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.mala.PhraseOptionUiModel

data class MalaState(
    val isLoading: Boolean = true,
    val bead: Int = 0,
    val round: Int = 1,
    val beadsPerRound: Int = 108,
    val isRoundComplete: Boolean = false,
    val isPaused: Boolean = false,
    val todayBeads: Int = 0,
    val sessionMinutes: Int = 0,
    val todayMinutes: Int = 0,
    val showResetConfirm: Boolean = false,
    val settings: MalaSettingsState = MalaSettingsState(),
    val phrase: MalaPhraseState = MalaPhraseState(),
)

data class MalaSettingsState(
    val showSheet: Boolean = false,
    val isBeadHapticEnabled: Boolean = true,
    val isBeadSoundEnabled: Boolean = false,
    val isRoundBellEnabled: Boolean = true,
    val volume: Float = 0.6f,
    val isKeepScreenOn: Boolean = true,
    val isAntiMistouchEnabled: Boolean = true,
    val pendingBeadsPerRound: Int? = null,
)

data class MalaPhraseState(
    val showSheet: Boolean = false,
    val phraseId: String = "a_di_da",
    val customPhrase: String = "",
    val phraseText: String? = null,
    val options: List<PhraseOptionUiModel> = emptyList(),
    val draftId: String = "a_di_da",
    val draftCustom: String = "",
) {
    val canConfirm: Boolean get() = draftId != MalaPhrase.CUSTOM || draftCustom.isNotBlank()
}

object MalaPhrase {
    const val CUSTOM = "custom"
    const val NONE = "none"
    const val MAX_LENGTH = 60
}
