package com.decoutkhanqindev.hoadang.feature.sutra.presentation.model

import com.decoutkhanqindev.hoadang.core.domain.model.Sutra

data class SutraListItemUiModel(
    val sutraId: String,
    val title: String,
    val minutes: Int,
    val partCount: Int,
    val isFavorite: Boolean,
)

fun Sutra.toListItemUiModel(isFavorite: Boolean) = SutraListItemUiModel(
    sutraId = id,
    title = title,
    minutes = minutes,
    partCount = parts.size,
    isFavorite = isFavorite,
)
