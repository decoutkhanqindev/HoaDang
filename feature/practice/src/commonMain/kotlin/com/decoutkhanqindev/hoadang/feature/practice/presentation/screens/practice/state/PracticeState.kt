package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state

import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.MalaProgressUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.MindfulnessSummaryUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.ReadingProgressUiModel

data class PracticeState(
    val isLoading: Boolean = true,
    val malaInProgress: MalaProgressUiModel? = null,
    val readingInProgress: ReadingProgressUiModel? = null,
    val todayStrikes: Int = 0,
    val todayBeads: Int = 0,
    val sutraCount: Int = 0,
    val mindfulness: MindfulnessSummaryUiModel = MindfulnessSummaryUiModel(),
)
