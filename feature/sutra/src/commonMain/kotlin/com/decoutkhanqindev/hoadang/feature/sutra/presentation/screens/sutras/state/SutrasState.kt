package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.ReadingProgressUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraChipUiModel

data class SutrasState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val inProgress: ReadingProgressUiModel? = null,
    val favorites: List<SutraChipUiModel> = emptyList(),
    val categories: List<SutraCategoryUiModel> = emptyList(),
)
