package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state

sealed interface InstrumentEffect {
    data object PlayGoalHaptic : InstrumentEffect

    data object AutoBeat : InstrumentEffect

    data class PreviewSound(val soundId: String) : InstrumentEffect

    data object NavigateBack : InstrumentEffect
}
