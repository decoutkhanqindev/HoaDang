package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state

sealed interface MalaEffect {
    data class PlayBeadFeedback(val isRoundEnd: Boolean, val isSwipe: Boolean) : MalaEffect

    data object NavigateBack : MalaEffect
}
