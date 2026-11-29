package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic

@Composable
fun AppRejectHapticEffect(hasError: Boolean) {
    val haptic = LocalHaptic.current
    var hadError by remember { mutableStateOf(hasError) }

    DisposableEffect(hasError) {
        if (hasError && !hadError) haptic(HapticToken.REJECT)
        hadError = hasError
        onDispose {}
    }
}
