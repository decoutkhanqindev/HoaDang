package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch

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
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SutraSearchScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<SutraSearchViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is SutraSearchEffect.NavigateToSutra -> backStack.navigateTo(AppDestination.SutraDestination(effect.sutraId))
                    is SutraSearchEffect.NavigateToCategory -> backStack.navigateTo(AppDestination.SutraListDestination(effect.categoryId))
                    SutraSearchEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Sutra search effect failed" } },
        )
    }

    SutraSearchContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}
