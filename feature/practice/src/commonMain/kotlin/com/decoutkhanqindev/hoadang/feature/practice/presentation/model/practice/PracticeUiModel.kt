package com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice

import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.domain.model.InProgressSutra
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings

data class MalaProgressUiModel(
    val bead: Int,
    val beadsPerRound: Int,
    val round: Int,
)

data class ReadingProgressUiModel(
    val contentId: String,
    val title: String,
    val partIndex: Int,
    val partCount: Int,
)

data class MindfulnessSummaryUiModel(
    val isEnabled: Boolean = false,
    val intervalMinutes: Int = 0,
    val windowStart: String = "",
    val windowEnd: String = "",
)

fun InProgressSutra.toReadingProgressUiModel(): ReadingProgressUiModel = ReadingProgressUiModel(
    contentId = sutra.id,
    title = sutra.title,
    partIndex = state.partIndex + 1,
    partCount = sutra.parts.size,
)

fun MindfulnessSettings.toMindfulnessSummaryUiModel(): MindfulnessSummaryUiModel = MindfulnessSummaryUiModel(
    isEnabled = isEnabled,
    intervalMinutes = intervalMinutes,
    windowStart = time24(windowStart),
    windowEnd = time24(windowEnd),
)
