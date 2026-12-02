package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state

import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.PrayerLinkUiModel

data class FestivalState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: FestivalHeaderUiModel? = null,
    val hasVegetarianOption: Boolean = false,
    val isVegetarian: Boolean = false,
    val offerings: List<OfferingItemUiModel> = emptyList(),
    val prayers: List<PrayerLinkUiModel> = emptyList(),
    val tips: List<String> = emptyList(),
    val isReminderEnabled: Boolean = false,
    val reminderDaysBefore: List<Int> = emptyList(),
)
