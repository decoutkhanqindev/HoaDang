package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SutraListScreen(
    backStack: NavBackStack<NavKey>,
    categoryId: String,
) {
    val viewModel = koinViewModel<SutraListViewModel> { parametersOf(categoryId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is SutraListEffect.NavigateToSutra -> backStack.navigateTo(AppDestination.SutraDestination(effect.sutraId))
                    is SutraListEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    SutraListEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Sutra list effect failed" } },
        )
    }

    SutraListContent(
        state = state,
        onIntent = viewModel::onIntent,
        toastState = toastState,
    )
}
