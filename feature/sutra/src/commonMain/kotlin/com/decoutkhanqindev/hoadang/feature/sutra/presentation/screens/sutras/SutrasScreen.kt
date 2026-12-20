package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SutrasScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<SutrasViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    SutrasEffect.NavigateToSearch -> backStack.navigateTo(AppDestination.SutraSearchDestination)
                    is SutrasEffect.NavigateToSutra -> backStack.navigateTo(AppDestination.SutraDestination(effect.sutraId))
                    is SutrasEffect.NavigateToCategory -> backStack.navigateTo(AppDestination.SutraListDestination(effect.categoryId))
                    is SutrasEffect.NavigateToReader ->
                        backStack.navigateTo(AppDestination.ReaderDestination(contentType = "sutra", contentId = effect.sutraId))
                    SutrasEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Sutras effect failed" } },
        )
    }

    SutrasContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}
