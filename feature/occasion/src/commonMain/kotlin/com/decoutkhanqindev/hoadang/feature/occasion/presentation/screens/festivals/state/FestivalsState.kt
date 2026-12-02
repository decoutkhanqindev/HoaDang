package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state

import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHighlightUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalRowUiModel

data class FestivalsState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val upcoming: List<FestivalHighlightUiModel> = emptyList(),
    val yearRows: List<FestivalRowUiModel> = emptyList(),
)
