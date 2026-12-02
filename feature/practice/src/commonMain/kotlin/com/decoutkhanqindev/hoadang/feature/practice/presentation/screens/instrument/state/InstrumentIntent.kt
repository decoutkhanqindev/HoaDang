package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state

import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue

sealed interface InstrumentIntent {
    sealed interface Strike : InstrumentIntent {
        data object Strike : InstrumentIntent.Strike

        data class SelectInstrument(val instrument: InstrumentValue) : InstrumentIntent.Strike

        data object RequestReset : InstrumentIntent.Strike

        data object ConfirmReset : InstrumentIntent.Strike

        data object DismissReset : InstrumentIntent.Strike

        data object ContinueAfterGoal : InstrumentIntent.Strike

        data object TickClock : InstrumentIntent.Strike
    }

    sealed interface Auto : InstrumentIntent {
        data object StartAuto : Auto

        data object StopAuto : Auto

        data class ChangeTempo(val bpm: Int) : Auto

        data object PauseForBackground : Auto
    }

    sealed interface Sound : InstrumentIntent {
        data object ShowSoundSheet : Sound

        data object DismissSoundSheet : Sound

        data class SelectSheetInstrument(val instrument: InstrumentValue) : Sound

        data class SelectSound(val soundId: String) : Sound

        data class PreviewSound(val soundId: String) : Sound

        data class ChangeVolume(val volume: Float) : Sound

        data class ToggleMute(val isMuted: Boolean) : Sound

        data class TogglePlayInSilentMode(val isEnabled: Boolean) : Sound
    }

    sealed interface Goal : InstrumentIntent {
        data object ShowGoalSheet : Goal

        data object DismissGoalSheet : Goal

        data class SelectGoal(val goal: Int) : Goal

        data object SelectCustomGoal : Goal

        data class ChangeCustomGoal(val text: String) : Goal

        data object ConfirmGoal : Goal
    }

    data object NavigateBack : InstrumentIntent
}
