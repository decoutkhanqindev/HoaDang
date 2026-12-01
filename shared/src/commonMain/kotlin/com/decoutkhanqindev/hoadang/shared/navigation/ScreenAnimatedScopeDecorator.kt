package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha12
import com.decoutkhanqindev.hoadang.core.ui.LocalScreenAnimatedScope
import com.decoutkhanqindev.hoadang.core.ui.LocalScreenVisibility

@Composable
internal fun rememberScreenAnimatedScopeNavEntryDecorator(motion: ScreenMotion): NavEntryDecorator<NavKey> = remember(motion) {
    NavEntryDecorator { entry ->
        val scope = LocalNavAnimatedContentScope.current
        val visibility = scope.rememberScreenVisibility(motion)

        CompositionLocalProvider(
            LocalScreenAnimatedScope provides scope,
            LocalScreenVisibility provides visibility,
        ) {
            Box(modifier = Modifier.screenDim(scope.transition, motion, visibility)) { entry.Content() }
        }
    }
}

@Composable
internal fun rememberScreenVisibilityNavEntryDecorator(motion: ScreenMotion): NavEntryDecorator<NavKey> = remember(motion) {
    NavEntryDecorator { entry ->
        val parent = LocalScreenVisibility.current
        val own = LocalNavAnimatedContentScope.current.rememberScreenVisibility(motion)
        val visibility = remember(parent, own) { { parent() * own() } }

        CompositionLocalProvider(LocalScreenVisibility provides visibility) { entry.Content() }
    }
}

@Composable
private fun AnimatedVisibilityScope.rememberScreenVisibility(motion: ScreenMotion): () -> Float {
    val isAnimated = LocalMotionLevel.current == MotionLevel.FULL
    val visibility = transition.animateFloat(
        transitionSpec = {
            when {
                !isAnimated -> snap()
                motion.isPredictive -> tween(motion.predictiveDurationMillis)
                else -> tween(AppMotion.DurationMillis.Calm, easing = AppMotion.Easing.Calm)
            }
        },
        label = "ScreenVisibility",
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    return remember(visibility) { { visibility.value } }
}

private fun Modifier.screenDim(
    transition: Transition<EnterExitState>,
    motion: ScreenMotion,
    visibility: () -> Float,
): Modifier = drawWithContent {
    drawContent()
    if (!motion.isDimmedScreen(isEntering = transition.targetState == EnterExitState.Visible)) return@drawWithContent
    val amount = 1f - visibility()
    if (amount > 0f) drawRect(Scrim0F141EAlpha12, alpha = amount)
}
