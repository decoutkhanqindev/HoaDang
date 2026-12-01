package com.decoutkhanqindev.hoadang.shared

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.ui.LocalLotusBackdropState
import com.decoutkhanqindev.hoadang.core.ui.LocalSharedTransitionScope
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdropState
import com.decoutkhanqindev.hoadang.shared.navigation.AppNavDisplay
import com.decoutkhanqindev.hoadang.shared.navigation.LaunchRequest
import org.koin.compose.koinInject

@Composable
fun App(
    launchRequest: LaunchRequest? = null,
    onLaunchRequestHandled: () -> Unit = {},
) {
    val dataStoreManager: DataStoreManager = koinInject()
    val motionManager: MotionManager = koinInject()
    val hapticManager: HapticManager = koinInject()
    val displayPrefs by dataStoreManager.display.collectAsStateWithLifecycle()
    val motionLevel by motionManager.level.collectAsStateWithLifecycle()

    val display = displayPrefs ?: return

    Theme(
        isDark = when (display.themeMode) {
            "dark" -> true
            "light" -> false
            else -> isSystemInDarkTheme()
        },
        fontScaleFactor = when (display.fontLevel) {
            "large" -> 1.15f
            "xlarge" -> 1.3f
            else -> 1f
        },
        motionLevel = motionLevel,
        onHaptic = { token -> if (display.isHapticEnabled) hapticManager.perform(token) },
    ) {
        SharedTransitionLayout {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this,
                LocalLotusBackdropState provides remember { LotusBackdropState() },
            ) {
                AppNavDisplay(launchRequest, onLaunchRequestHandled)
            }
        }
    }
}
