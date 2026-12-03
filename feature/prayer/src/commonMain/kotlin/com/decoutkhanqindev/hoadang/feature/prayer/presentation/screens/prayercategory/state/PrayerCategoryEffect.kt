package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state

import org.jetbrains.compose.resources.StringResource

sealed interface PrayerCategoryEffect {
    data class NavigateToPrayer(val prayerId: String, val source: String) : PrayerCategoryEffect

    data class ShowMessage(val message: StringResource) : PrayerCategoryEffect

    data object NavigateBack : PrayerCategoryEffect
}
