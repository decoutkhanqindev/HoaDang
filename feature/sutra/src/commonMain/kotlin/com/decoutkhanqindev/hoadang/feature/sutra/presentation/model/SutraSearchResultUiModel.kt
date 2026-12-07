package com.decoutkhanqindev.hoadang.feature.sutra.presentation.model

import com.decoutkhanqindev.hoadang.core.common.foldedMatchRanges
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra

data class SutraSearchResultUiModel(
    val sutraId: String,
    val title: String,
    val categoryName: String,
    val minutes: Int,
    val iconKey: String,
    val matchRanges: List<IntRange>,
)

fun Sutra.toSearchResultUiModel(categories: Map<String, SutraCategoryUiModel>, query: String): SutraSearchResultUiModel {
    val category = categories[categoryId]
    return SutraSearchResultUiModel(
        sutraId = id,
        title = title,
        categoryName = category?.name.orEmpty(),
        minutes = minutes,
        iconKey = category?.iconKey.orEmpty(),
        matchRanges = title.foldedMatchRanges(query),
    )
}
