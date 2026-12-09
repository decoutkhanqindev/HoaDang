package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state

import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.PrayerLinkUiModel

data class FestivalState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: FestivalHeaderUiModel? = null,
    val prayers: List<PrayerLinkUiModel> = emptyList(),
    val tips: List<String> = emptyList(),
    val offering: FestivalOfferingState = FestivalOfferingState(),
    val reminder: FestivalReminderState = FestivalReminderState(),
)

data class FestivalOfferingState(
    val hasVegetarianOption: Boolean = false,
    val isVegetarian: Boolean = false,
    val items: List<OfferingItemUiModel> = emptyList(),
    val showAddOffering: Boolean = false,
    val newOfferingName: String = "",
    val showRemoveOffering: Boolean = false,
    val removingOffering: OfferingItemUiModel? = null,
)

data class FestivalReminderState(
    val isEnabled: Boolean = false,
    val daysBefore: List<Int> = emptyList(),
)
