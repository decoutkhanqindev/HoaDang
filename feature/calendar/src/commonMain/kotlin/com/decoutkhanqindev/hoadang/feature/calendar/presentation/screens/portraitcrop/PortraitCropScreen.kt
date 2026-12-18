package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropEffect
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_open_failed
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PortraitCropScreen(
    backStack: NavBackStack<NavKey>,
    sourcePath: String,
    onCropped: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<PortraitCropViewModel> { parametersOf(sourcePath) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val systemBarsManager = koinInject<SystemBarsManager>()

    LifecycleResumeEffect(systemBarsManager) {
        systemBarsManager.setDarkBackground(tag, isDark = true)
        onPauseOrDispose { systemBarsManager.setDarkBackground(tag, isDark = false) }
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is PortraitCropEffect.NavigateBackWithCrop -> {
                        onCropped(effect.tmpPath)
                        backStack.navigateBack()
                    }
                    is PortraitCropEffect.NavigateBack -> {
                        if (effect.hasFailed) onMessage(getString(Res.string.portrait_crop_open_failed))
                        backStack.navigateBack()
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Portrait crop effect failed" } },
        )
    }

    PortraitCropContent(state = state, onIntent = viewModel::onIntent)
}
