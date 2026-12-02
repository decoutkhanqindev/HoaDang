package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state

sealed interface MalaEffect {
    data class PlayBeadFeedback(val isRoundEnd: Boolean) : MalaEffect

    data object NavigateBack : MalaEffect
}
