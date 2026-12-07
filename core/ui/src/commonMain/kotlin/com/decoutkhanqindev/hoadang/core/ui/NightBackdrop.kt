package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppNightBackdrop

@Composable
fun NightBackdrop(
    modifier: Modifier = Modifier,
    dim: () -> Float = { 0f },
) {
    val state = LocalLotusBackdropState.current
    val visibility by rememberUpdatedState(LocalScreenVisibility.current)
    val night = remember { { visibility() } }

    DisposableEffect(state, night) {
        state?.addNight(night)
        onDispose { state?.removeNight(night) }
    }

    AppNightBackdrop(modifier = modifier, dim = dim)
}
