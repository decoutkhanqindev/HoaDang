package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

class AppToastState {
    internal val hostState = SnackbarHostState()

    suspend fun show(message: String, actionLabel: String? = null): Boolean =
        hostState.showAppToast(AppToastData(message, actionLabel)) == SnackbarResult.ActionPerformed
}

@Composable
fun rememberAppToastState(): AppToastState = remember { AppToastState() }

@Composable
fun AppToastHost(
    state: AppToastState,
    modifier: Modifier = Modifier,
) {
    AppToastHost(hostState = state.hostState, modifier = modifier)
}
