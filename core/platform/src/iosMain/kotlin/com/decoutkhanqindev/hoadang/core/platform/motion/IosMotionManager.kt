package com.decoutkhanqindev.hoadang.core.platform.motion

import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.recoverCatching
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSProcessInfoPowerStateDidChangeNotification
import platform.Foundation.lowPowerModeEnabled
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIAccessibilityReduceMotionStatusDidChangeNotification

class IosMotionManager : MotionManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val level: StateFlow<MotionLevel> = callbackFlow {
        val center = NSNotificationCenter.defaultCenter
        val observers = listOf(
            UIAccessibilityReduceMotionStatusDidChangeNotification,
            NSProcessInfoPowerStateDidChangeNotification,
        ).map { name ->
            center.addObserverForName(name, null, null) { trySend(currentLevel()) }
        }
        trySend(currentLevel())
        awaitClose { observers.forEach(center::removeObserver) }
    }
        .distinctUntilChanged()
        .recoverCatching { throwable ->
            log(tag).e(throwable) { "Motion level failed, using full motion" }
            emit(MotionLevel.FULL)
        }
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), currentLevel())

    private fun currentLevel(): MotionLevel = when {
        UIAccessibilityIsReduceMotionEnabled() -> MotionLevel.REDUCED
        NSProcessInfo.processInfo.lowPowerModeEnabled -> MotionLevel.REDUCED
        else -> MotionLevel.FULL
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
