package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state

import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.MindfulnessSheetValue
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

data class MindfulnessBellState(
    val isLoading: Boolean = true,
    val isEnabled: Boolean = false,
    val intervalMinutes: Int = 30,
    val windowStart: LocalTime = LocalTime(7, 0),
    val windowEnd: LocalTime = LocalTime(21, 0),
    val days: Set<DayOfWeek> = emptySet(),
    val bell: BellSoundValue = BellSoundValue.SMALL,
    val nextAt: LocalTime? = null,
    val canScheduleExact: Boolean = true,
    val sheet: MindfulnessSheetValue? = null,
    val draftMinuteOfDay: Int = 0,
)
