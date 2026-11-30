package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state

import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.CurrentHourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.DayDetailHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.HourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.PrayerShortcutUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DayLeafUiModel
import kotlinx.datetime.LocalDate

data class DayDetailState(
    val isLoading: Boolean = true,
    val date: LocalDate? = null,
    val header: DayDetailHeaderUiModel? = null,
    val goodHours: List<HourUiModel> = emptyList(),
    val currentHour: CurrentHourUiModel? = null,
    val goodFor: List<String> = emptyList(),
    val avoidFor: List<String> = emptyList(),
    val goodStars: List<String> = emptyList(),
    val badStars: List<String> = emptyList(),
    val clashingAges: List<String> = emptyList(),
    val prayerShortcut: PrayerShortcutUiModel? = null,
    val hasError: Boolean = false,
    val leaf: DayLeafUiModel? = null,
    val showShareDay: Boolean = false,
    val isPreparingImage: Boolean = false,
) {
    val hasAlmanac: Boolean
        get() = goodHours.isNotEmpty() || goodFor.isNotEmpty() || avoidFor.isNotEmpty() ||
            goodStars.isNotEmpty() || badStars.isNotEmpty() || clashingAges.isNotEmpty()
}
