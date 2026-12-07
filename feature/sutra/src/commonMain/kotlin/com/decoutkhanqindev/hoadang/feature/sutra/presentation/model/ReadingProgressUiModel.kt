package com.decoutkhanqindev.hoadang.feature.sutra.presentation.model

import com.decoutkhanqindev.hoadang.core.domain.model.InProgressSutra

data class ReadingProgressUiModel(
    val contentId: String,
    val title: String,
    val partIndex: Int,
    val partCount: Int,
)

fun InProgressSutra.toUiModel(): ReadingProgressUiModel {
    val partCount = sutra.parts.size.coerceAtLeast(1)
    return ReadingProgressUiModel(
        contentId = sutra.id,
        title = sutra.title,
        partIndex = state.partIndex.coerceIn(0, partCount - 1),
        partCount = partCount,
    )
}
