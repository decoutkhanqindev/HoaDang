package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraSearchResultUiModel

data class SutraSearchState(
    val query: String = "",
    val results: List<SutraSearchResultUiModel> = emptyList(),
    val hasSearched: Boolean = false,
    val categories: List<SutraCategoryUiModel> = emptyList(),
)
