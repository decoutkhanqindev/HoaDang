package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraListItemUiModel

data class SutraListState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val title: String = "",
    val items: List<SutraListItemUiModel> = emptyList(),
)
