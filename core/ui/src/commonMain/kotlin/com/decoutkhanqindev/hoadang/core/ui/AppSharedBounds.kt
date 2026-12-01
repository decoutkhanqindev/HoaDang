package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel

@Composable
fun Modifier.appSharedBounds(key: Any, shape: Shape): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val animatedScope = LocalScreenAnimatedScope.current ?: return this
    if (LocalMotionLevel.current != MotionLevel.FULL) return this

    return with(sharedScope) {
        this@appSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = animatedScope,
            enter = fadeIn(tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter)),
            exit = fadeOut(tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit)),
            boundsTransform = BoundsTransform { _, _ ->
                tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter)
            },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}
