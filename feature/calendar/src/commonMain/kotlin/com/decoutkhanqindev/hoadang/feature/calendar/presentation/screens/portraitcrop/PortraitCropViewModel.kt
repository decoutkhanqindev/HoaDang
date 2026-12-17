package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropState
import kotlinx.coroutines.launch

class PortraitCropViewModel(
    private val sourcePath: String,
    private val portraitManager: PortraitManager,
) : BaseViewModel<PortraitCropState, PortraitCropIntent, PortraitCropEffect>(PortraitCropState()) {
    init {
        viewModelScope.launch {
            val image = portraitManager.loadForCrop(sourcePath)
            if (image == null) {
                updateState { copy(isLoading = false, hasError = true) }
                sendEffect(PortraitCropEffect.NavigateBack(hasFailed = true))
            } else {
                updateState { copy(isLoading = false, image = image) }
            }
        }
    }

    override fun onIntent(intent: PortraitCropIntent) = when (intent) {
        is PortraitCropIntent.ConfirmCrop -> confirmCrop(intent.crop)
        PortraitCropIntent.NavigateBack -> sendEffect(PortraitCropEffect.NavigateBack())
    }

    private fun confirmCrop(crop: CropSpec) {
        val current = state.value
        if (current.isSaving || current.image == null) return
        updateState { copy(isSaving = true) }
        viewModelScope.launchNonCancellable {
            val tmpPath = portraitManager.saveCropped(sourcePath, crop)
            if (tmpPath == null) {
                updateState { copy(isSaving = false) }
                sendEffect(PortraitCropEffect.NavigateBack(hasFailed = true))
            } else {
                sendEffect(PortraitCropEffect.NavigateBackWithCrop(tmpPath))
            }
        }
    }
}
