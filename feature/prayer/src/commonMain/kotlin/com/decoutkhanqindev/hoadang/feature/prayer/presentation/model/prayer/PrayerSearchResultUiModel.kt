package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.common.foldedMatchRanges
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer

data class PrayerSearchResultUiModel(
    val prayerId: String,
    val title: String,
    val subtitle: String,
    val matchRanges: List<IntRange>,
)

fun Prayer.toSearchResultUiModel(categoryNames: Map<String, String>, query: String) = PrayerSearchResultUiModel(
    prayerId = id,
    title = title,
    subtitle = categoryNames[categoryId].orEmpty(),
    matchRanges = title.foldedMatchRanges(query),
)
