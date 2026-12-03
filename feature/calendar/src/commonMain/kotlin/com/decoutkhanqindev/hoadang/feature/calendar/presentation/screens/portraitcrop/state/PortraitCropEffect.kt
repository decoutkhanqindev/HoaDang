package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state

sealed interface PortraitCropEffect {
    data class NavigateBackWithCrop(val tmpPath: String) : PortraitCropEffect

    data class NavigateBack(val hasFailed: Boolean = false) : PortraitCropEffect
}
