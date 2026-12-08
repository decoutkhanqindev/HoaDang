package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoEffect
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_da_cap_nhat
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ContentInfoScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<ContentInfoViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is ContentInfoEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    is ContentInfoEffect.ShowUpdatedMessage ->
                        launch { toastState.show(getString(Res.string.content_info_da_cap_nhat, effect.contentVersion)) }
                    ContentInfoEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Content info effect failed" } },
        )
    }

    ContentInfoContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
