package com.decoutkhanqindev.hoadang.shared

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHostState
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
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
    systemFontScale: Float? = null,
) {
    val dataStoreManager: DataStoreManager = koinInject()
    val motionManager: MotionManager = koinInject()
    val hapticManager: HapticManager = koinInject()
    val systemBarsManager: SystemBarsManager = koinInject()
    val displayPrefs by dataStoreManager.display.collectAsStateWithLifecycle()
    val motionLevel by motionManager.level.collectAsStateWithLifecycle()

    val display = displayPrefs ?: return

    val isDark = when (display.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    SideEffect { systemBarsManager.setDarkBackground("theme", isDark) }

    Theme(
        isDark = isDark,
        fontScaleFactor = when (display.fontLevel) {
            "large" -> 1.15f
            "xlarge" -> 1.3f
            else -> 1f
        },
        systemFontScale = systemFontScale,
        motionLevel = motionLevel,
        onHaptic = { token -> if (display.isHapticEnabled) hapticManager.perform(token) },
    ) {
        val sheetHost = remember { AppSheetHostState() }

        CompositionLocalProvider(LocalAppSheetHost provides sheetHost) {
            Box(modifier = Modifier.fillMaxSize()) {
                SharedTransitionLayout(
                    modifier = Modifier
                        .appBlurSource(zIndex = 10f, key = sheetHost)
                        .then(if (sheetHost.hasSheets) Modifier.clearAndSetSemantics {} else Modifier),
                ) {
                    CompositionLocalProvider(
                        LocalSharedTransitionScope provides this,
                        LocalLotusBackdropState provides remember { LotusBackdropState() },
                    ) {
                        AppNavDisplay(launchRequest, onLaunchRequestHandled)
                    }
                }
                AppSheetHost(state = sheetHost)
            }
            if (sheetHost.hasOpenSheet) {
                NavigationBackHandler(
                    state = rememberNavigationEventState(NavigationEventInfo.None),
                    onBackCompleted = { sheetHost.dismissTopSheet() },
                )
            }
        }
    }
}
