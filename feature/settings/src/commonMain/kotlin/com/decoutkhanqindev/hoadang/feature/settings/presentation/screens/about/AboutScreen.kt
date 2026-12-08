package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutEffect
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_gop_y_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_gop_y_tieu_de
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_khong_mo_duoc
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AboutScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<AboutViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val systemSettingsManager = koinInject<SystemSettingsManager>()
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is AboutEffect.OpenUrl -> if (!systemSettingsManager.openUrl(effect.url)) {
                        launch { toastState.show(getString(Res.string.about_khong_mo_duoc)) }
                    }
                    is AboutEffect.OpenFeedbackEmail -> {
                        val isOpened = systemSettingsManager.openEmail(
                            to = effect.to,
                            subject = getString(Res.string.about_gop_y_tieu_de),
                            body = getString(
                                Res.string.about_gop_y_noi_dung,
                                effect.versionName,
                                effect.versionCode,
                                effect.contentVersion,
                                effect.osVersion,
                            ),
                        )
                        if (!isOpened) launch { toastState.show(getString(Res.string.about_khong_mo_duoc)) }
                    }
                    is AboutEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    AboutEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "About effect failed" } },
        )
    }

    AboutContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
