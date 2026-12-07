package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state

import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.SetupSheetValue

data class MeditationSetupState(
    val durationMinutes: Int = 20,
    val startBell: BellSoundValue = BellSoundValue.FAMILY,
    val isIntervalEnabled: Boolean = false,
    val intervalMinutes: Int = 5,
    val intervalBell: BellSoundValue = BellSoundValue.SMALL,
    val endBell: BellSoundValue = BellSoundValue.KHANH,
    val isPrepareEnabled: Boolean = true,
    val sheet: SetupSheetValue? = null,
    val draftDurationMinutes: Int = 20,
) {
    val isIntervalTooLong: Boolean get() = intervalMinutes >= durationMinutes
}
