package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class AppSheetHostState {
    internal val sheets = mutableStateListOf<AppSheetEntry>()

    val hasSheets: Boolean
        get() = sheets.isNotEmpty()

    val hasOpenSheet: Boolean
        get() = sheets.any { it.visibleState.targetState }

    fun dismissTopSheet() {
        sheets.lastOrNull { it.visibleState.targetState }?.onDismissRequest?.invoke()
    }
}

internal class AppSheetEntry(val visibleState: MutableTransitionState<Boolean>) {
    var onDismissRequest: () -> Unit = {}
    var locals: CompositionLocalContext? by mutableStateOf(null)
    var content: @Composable () -> Unit by mutableStateOf({})
}

@Composable
fun AppSheetHost(
    state: AppSheetHostState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        state.sheets.forEach { entry ->
            key(entry) {
                val locals = entry.locals
                if (locals != null) {
                    CompositionLocalProvider(locals) { entry.content() }
                }
            }
        }
    }
}
