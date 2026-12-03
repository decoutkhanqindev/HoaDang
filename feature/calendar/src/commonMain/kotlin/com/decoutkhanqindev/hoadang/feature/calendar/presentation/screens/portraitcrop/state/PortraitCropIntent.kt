package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state

import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec

sealed interface PortraitCropIntent {
    data class ConfirmCrop(val crop: CropSpec) : PortraitCropIntent

    data object NavigateBack : PortraitCropIntent
}
