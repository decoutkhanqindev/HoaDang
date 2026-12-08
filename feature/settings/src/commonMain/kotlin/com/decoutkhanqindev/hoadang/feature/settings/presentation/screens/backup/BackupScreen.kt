package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupIntent
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BackupScreen(
    backStack: NavBackStack<NavKey>,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<BackupViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.isBusy,
        onBackCompleted = { viewModel.onIntent(BackupIntent.NavigateBack) },
    )

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is BackupEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    is BackupEffect.NavigateBack -> {
                        effect.message?.let { onMessage(getString(it)) }
                        backStack.navigateBack()
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Backup effect failed" } },
        )
    }

    BackupContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
