package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraDetailUiModel

data class SutraState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val detail: SutraDetailUiModel? = null,
    val isFavorite: Boolean = false,
    val hasProgress: Boolean = false,
)
