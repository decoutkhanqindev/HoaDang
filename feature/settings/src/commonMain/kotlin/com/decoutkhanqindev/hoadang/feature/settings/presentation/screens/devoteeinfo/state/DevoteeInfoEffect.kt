package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state

import org.jetbrains.compose.resources.StringResource

sealed interface DevoteeInfoEffect {
    data class ShowMessage(val message: StringResource) : DevoteeInfoEffect
    data class NavigateBack(val message: StringResource? = null) : DevoteeInfoEffect
}
