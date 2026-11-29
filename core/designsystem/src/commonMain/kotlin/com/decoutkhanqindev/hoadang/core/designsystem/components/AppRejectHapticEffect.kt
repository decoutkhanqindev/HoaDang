package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic

@Composable
fun AppRejectHapticEffect(hasError: Boolean) {
    val haptic = LocalHaptic.current
    val hadError = remember { booleanArrayOf(hasError) }

    SideEffect(hasError) {
        if (hasError && !hadError[0]) haptic(HapticToken.REJECT)
        hadError[0] = hasError
    }
}
