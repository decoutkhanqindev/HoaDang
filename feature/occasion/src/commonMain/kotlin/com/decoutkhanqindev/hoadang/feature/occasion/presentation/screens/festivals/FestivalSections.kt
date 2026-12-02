package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals

import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionInstance
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHighlightUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalRowUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.toHighlightUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.toRowUiModel

data class FestivalSections(
    val upcoming: List<FestivalHighlightUiModel>,
    val yearRows: List<FestivalRowUiModel>,
) {
    companion object {
        const val UPCOMING_DAYS = 14
    }
}

fun buildFestivalSections(instances: List<OccasionInstance>): FestivalSections {
    val upcoming = instances.filter { it.daysLeft in 0..FestivalSections.UPCOMING_DAYS }
    val upcomingIds = upcoming.mapTo(mutableSetOf()) { it.occasion.id }
    val later = instances.filter { it.daysLeft > FestivalSections.UPCOMING_DAYS }
    val monthly = later
        .filter { it.occasion.rule is OccasionDateRule.LunarMonthly && it.occasion.id !in upcomingIds }
        .groupBy { it.occasion.id }
        .map { (_, list) -> list.minBy { it.date } }
    val yearly = later.filter { it.occasion.rule !is OccasionDateRule.LunarMonthly }
    val past = instances.filter { it.isPast && it.occasion.rule !is OccasionDateRule.LunarMonthly }
    return FestivalSections(
        upcoming = upcoming.sortedBy { it.date }.map { it.toHighlightUiModel() },
        yearRows = (monthly + yearly).sortedBy { it.date }.map { it.toRowUiModel() } + past.sortedBy { it.date }.map { it.toRowUiModel() },
    )
}
