package com.decoutkhanqindev.hoadang.shared

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdropState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHostState
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.ui.LocalSharedTransitionScope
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
    val displayPrefs by dataStoreManager.display.collectAsStateWithLifecycle()
    val motionLevel by motionManager.level.collectAsStateWithLifecycle()

    val display = displayPrefs ?: return
    val hapticFeedback = LocalHapticFeedback.current

    Theme(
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
        val paperBackdropState = remember { AppPaperBackdropState() }

        LaunchedEffect(Unit) { paperBackdropState.load(isAnimated = motionManager.level.value == MotionLevel.FULL) }

        CompositionLocalProvider(
            LocalAppSheetHost provides sheetHost,
            LocalPaperBackdrop provides paperBackdropState,
            LocalHapticFeedback provides if (display.isHapticEnabled) hapticFeedback else SilentHapticFeedback,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                SharedTransitionLayout(
                    modifier = Modifier
                        .appBlurSource(zIndex = 10f, key = sheetHost)
                        .then(if (sheetHost.hasSheets) Modifier.clearAndSetSemantics {} else Modifier),
                ) {
                    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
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

private object SilentHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}
