package com.decoutkhanqindev.hoadang.feature.sutra.presentation.model

import com.decoutkhanqindev.hoadang.core.domain.model.Sutra

data class SutraChipUiModel(
    val sutraId: String,
    val title: String,
)

fun Sutra.toChipUiModel() = SutraChipUiModel(sutraId = id, title = title)
