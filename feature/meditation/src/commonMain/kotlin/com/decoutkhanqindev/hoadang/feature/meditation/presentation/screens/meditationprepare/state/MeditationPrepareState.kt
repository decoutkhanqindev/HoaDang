package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state

import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings

data class MeditationPrepareState(
    val secondsLeft: Int = MeditationSettings.PREPARE_SECONDS,
)
