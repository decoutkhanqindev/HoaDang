package com.decoutkhanqindev.hoadang.core.designsystem.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos

@Composable
fun rememberFrameClock(
    isRunning: Boolean,
    onFrame: (dtSeconds: Float) -> Unit = {},
): State<Long> {
    val frameNanos = remember { mutableLongStateOf(0L) }
    val currentOnFrame by rememberUpdatedState(onFrame)

    LaunchedEffect(isRunning) {
        var lastNanos = -1L
        while (isRunning) {
            withFrameNanos { nanos ->
                currentOnFrame(if (lastNanos >= 0L) (nanos - lastNanos) / 1_000_000_000f else FixedStepClock.FIRST_FRAME_SECONDS)
                lastNanos = nanos
                frameNanos.longValue = nanos
            }
        }
    }

    return frameNanos
}
