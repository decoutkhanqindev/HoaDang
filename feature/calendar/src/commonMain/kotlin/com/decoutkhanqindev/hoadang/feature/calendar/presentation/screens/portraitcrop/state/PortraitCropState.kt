package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state

import androidx.compose.ui.graphics.ImageBitmap

data class PortraitCropState(
    val isLoading: Boolean = true,
    val image: ImageBitmap? = null,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
)
