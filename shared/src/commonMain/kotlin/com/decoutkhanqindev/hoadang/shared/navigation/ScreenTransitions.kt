package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation3.runtime.NavEntry
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion

internal object ScreenTransitions {
    private const val CROSSFADE_KEY = "hoadang.crossfade"
    private const val BEHIND_FRACTION = 4
    private const val PREDICTIVE_SCALE = 0.9f

    val crossfadeMetadata: Map<String, Any> = mapOf(CROSSFADE_KEY to true)

    fun isCrossfade(entry: NavEntry<*>?): Boolean = entry?.metadata?.containsKey(CROSSFADE_KEY) == true

    fun push(level: MotionLevel, isCrossfade: Boolean): ContentTransform = when {
        level == MotionLevel.MINIMAL -> none(targetZIndex = 0f)
        level == MotionLevel.REDUCED -> fade(AppMotion.DurationMillis.Quick, targetZIndex = 0f)
        isCrossfade -> fade(AppMotion.DurationMillis.Base, targetZIndex = 0f)
        else -> ContentTransform(
            targetContentEnter = slideInHorizontally(
                tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter),
            ) { it },
            initialContentExit = slideOutHorizontally(
                tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter),
            ) { -it / BEHIND_FRACTION },
        )
    }

    fun pop(level: MotionLevel): ContentTransform = when (level) {
        MotionLevel.MINIMAL -> none(targetZIndex = -1f)
        MotionLevel.REDUCED -> fade(AppMotion.DurationMillis.Quick, targetZIndex = -1f)
        MotionLevel.FULL -> ContentTransform(
            targetContentEnter = slideInHorizontally(
                tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit),
            ) { -it / BEHIND_FRACTION },
            initialContentExit = slideOutHorizontally(
                tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit),
            ) { it },
            targetContentZIndex = -1f,
        )
    }

    fun predictivePop(level: MotionLevel): ContentTransform = when (level) {
        MotionLevel.MINIMAL -> none(targetZIndex = -1f)
        MotionLevel.REDUCED -> fade(AppMotion.DurationMillis.Quick, targetZIndex = -1f)
        MotionLevel.FULL -> ContentTransform(
            targetContentEnter = slideInHorizontally(tween(AppMotion.DurationMillis.Base)) { -it / BEHIND_FRACTION },
            initialContentExit = scaleOut(tween(AppMotion.DurationMillis.Base), targetScale = PREDICTIVE_SCALE) +
                slideOutHorizontally(tween(AppMotion.DurationMillis.Base)) { it },
            targetContentZIndex = -1f,
        )
    }

    private fun fade(durationMillis: Int, targetZIndex: Float): ContentTransform = ContentTransform(
        targetContentEnter = fadeIn(tween(durationMillis)),
        initialContentExit = fadeOut(tween(durationMillis)),
        targetContentZIndex = targetZIndex,
    )

    private fun none(targetZIndex: Float): ContentTransform = ContentTransform(
        targetContentEnter = EnterTransition.None,
        initialContentExit = ExitTransition.None,
        targetContentZIndex = targetZIndex,
    )
}
