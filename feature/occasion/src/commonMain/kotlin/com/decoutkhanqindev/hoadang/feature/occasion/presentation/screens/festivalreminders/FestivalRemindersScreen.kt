package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FestivalRemindersScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<FestivalRemindersViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    FestivalRemindersEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Festival reminders effect failed" } },
        )
    }

    FestivalRemindersContent(state = state, onIntent = viewModel::onIntent)
}
