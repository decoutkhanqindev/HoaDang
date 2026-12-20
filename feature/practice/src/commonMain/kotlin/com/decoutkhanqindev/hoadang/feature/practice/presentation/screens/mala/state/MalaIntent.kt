package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state

sealed interface MalaIntent {
    sealed interface Bead : MalaIntent {
        data class Count(val isSwipe: Boolean) : Bead
    }

    sealed interface Session : MalaIntent {
        data object Pause : Session

        data object Resume : Session

        data object EndSession : Session

        data object RequestReset : Session

        data object ConfirmReset : Session

        data object DismissReset : Session

        data object PauseForBackground : Session
    }

    sealed interface Settings : MalaIntent {
        data object ShowSettingsSheet : Settings

        data object DismissSettingsSheet : Settings

        data class SelectBeadsPerRound(val beads: Int) : Settings

        data object ConfirmBeadsPerRound : Settings

        data object DismissBeadsPerRound : Settings

        data class ToggleBeadHaptic(val isEnabled: Boolean) : Settings

        data class ToggleBeadSound(val isEnabled: Boolean) : Settings

        data class ToggleRoundBell(val isEnabled: Boolean) : Settings

        data class ChangeVolume(val volume: Float) : Settings

        data class ToggleKeepScreenOn(val isEnabled: Boolean) : Settings

        data class ToggleAntiMistouch(val isEnabled: Boolean) : Settings
    }

    sealed interface Phrase : MalaIntent {
        data object ShowPhraseSheet : Phrase

        data object DismissPhraseSheet : Phrase

        data class SelectPhrase(val phraseId: String) : Phrase

        data class ChangeCustomPhrase(val text: String) : Phrase

        data object ConfirmPhrase : Phrase
    }

    data object NavigateBack : MalaIntent
}
