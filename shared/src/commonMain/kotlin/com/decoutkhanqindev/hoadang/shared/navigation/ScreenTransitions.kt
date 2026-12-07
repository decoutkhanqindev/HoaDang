package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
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
    private const val NIGHT_KEY = "hoadang.night"
    private const val NIGHT_SWITCH_MILLIS = 800
    private const val BEHIND_FRACTION = 4
    private const val PREDICTIVE_SCALE = 0.9f

    val crossfadeMetadata: Map<String, Any> = mapOf(CROSSFADE_KEY to true)

    fun isCrossfade(entry: NavEntry<*>?): Boolean = entry?.metadata?.containsKey(CROSSFADE_KEY) == true

    fun nightMetadata(fadeMillis: Int = AppMotion.DurationMillis.Calm): Map<String, Any> = mapOf(NIGHT_KEY to fadeMillis)

    fun nightFadeMillis(from: NavEntry<*>?, to: NavEntry<*>?): Int? {
        val fromNight = from?.metadata?.get(NIGHT_KEY) as? Int
        val toNight = to?.metadata?.get(NIGHT_KEY) as? Int
        return when {
            fromNight == null && toNight == null -> null
            fromNight == null || toNight == null -> NIGHT_SWITCH_MILLIS
            else -> toNight
        }
    }

    fun push(level: MotionLevel, isCrossfade: Boolean, nightFadeMillis: Int? = null): ContentTransform = when {
        level == MotionLevel.MINIMAL -> none(targetZIndex = 0f)
        level == MotionLevel.REDUCED -> fade(AppMotion.DurationMillis.Quick, targetZIndex = 0f)
        nightFadeMillis != null -> fade(nightFadeMillis, targetZIndex = 0f, easing = AppMotion.Easing.Calm)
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

    fun pop(level: MotionLevel, nightFadeMillis: Int? = null): ContentTransform = when {
        level == MotionLevel.MINIMAL -> none(targetZIndex = -1f)
        level == MotionLevel.REDUCED -> fade(AppMotion.DurationMillis.Quick, targetZIndex = -1f)
        nightFadeMillis != null -> fade(nightFadeMillis, targetZIndex = -1f, easing = AppMotion.Easing.Calm)
        else -> ContentTransform(
            targetContentEnter = slideInHorizontally(
                tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit),
            ) { -it / BEHIND_FRACTION },
            initialContentExit = slideOutHorizontally(
                tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit),
            ) { it },
            targetContentZIndex = -1f,
        )
    }

    fun predictivePop(level: MotionLevel, nightFadeMillis: Int? = null): ContentTransform = when {
        level == MotionLevel.MINIMAL -> none(targetZIndex = -1f)
        level == MotionLevel.REDUCED -> fade(AppMotion.DurationMillis.Quick, targetZIndex = -1f)
        nightFadeMillis != null -> fade(nightFadeMillis, targetZIndex = -1f, easing = AppMotion.Easing.Calm)
        else -> ContentTransform(
            targetContentEnter = slideInHorizontally(tween(AppMotion.DurationMillis.Base)) { -it / BEHIND_FRACTION },
            initialContentExit = scaleOut(tween(AppMotion.DurationMillis.Base), targetScale = PREDICTIVE_SCALE) +
                slideOutHorizontally(tween(AppMotion.DurationMillis.Base)) { it },
            targetContentZIndex = -1f,
        )
    }

    private fun fade(
        durationMillis: Int,
        targetZIndex: Float,
        easing: Easing = FastOutSlowInEasing,
    ): ContentTransform = ContentTransform(
        targetContentEnter = fadeIn(tween(durationMillis, easing = easing)),
        initialContentExit = fadeOut(tween(durationMillis, easing = easing)),
        targetContentZIndex = targetZIndex,
    )

    private fun none(targetZIndex: Float): ContentTransform = ContentTransform(
        targetContentEnter = EnterTransition.None,
        initialContentExit = ExitTransition.None,
        targetContentZIndex = targetZIndex,
    )
}
