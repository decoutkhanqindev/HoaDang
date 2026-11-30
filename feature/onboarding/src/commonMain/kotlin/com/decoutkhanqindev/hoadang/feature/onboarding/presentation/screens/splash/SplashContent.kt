package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIllustration
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLogo
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_blue
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_red
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape30dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.splash_hoa_dang
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.splash_lich_am_le_viet_tu_tap
import org.jetbrains.compose.resources.stringResource

@Composable
fun SplashContent(
    onIntent: (SplashIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val isAnimated = LocalMotionLevel.current == MotionLevel.FULL && !LocalInspectionMode.current
    val elapsed = remember { Animatable(if (isAnimated) 0f else 960f) }
    val currentOnIntent by rememberUpdatedState(onIntent)

    LaunchedEffect(elapsed) {
        elapsed.animateTo(960f, tween(durationMillis = 960, easing = LinearEasing))
        currentOnIntent(SplashIntent.EntranceShown)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource()
                .background(c.ground),
            contentAlignment = Alignment.Center,
        ) {
            AppIllustration(
                image = DesignRes.drawable.ill_lotus_blue,
                modifier = Modifier
                    .offset(x = (-115).dp, y = (-130).dp)
                    .bloom { elapsed.value },
                size = 150.dp,
                alpha = c.lotusAlpha,
            )
            AppIllustration(
                image = DesignRes.drawable.ill_lotus_red,
                modifier = Modifier
                    .offset(x = 108.dp, y = 72.dp)
                    .bloom { elapsed.value },
                size = 156.dp,
                alpha = c.lotusAlpha,
            )
        }
        AppGlass(
            modifier = Modifier
                .size(width = 260.dp, height = 267.dp)
                .graphicsLayer {
                    val t = phase(elapsed.value, 200f, 560f, AppMotion.Easing.Enter)
                    alpha = t
                    translationY = (1f - t) * 16.dp.toPx()
                    scaleX = 0.96f + 0.04f * t
                    scaleY = scaleX
                },
            shape = RoundedCornerShape30dp,
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                AppLogo(
                    modifier = Modifier.graphicsLayer {
                        val t = phase(elapsed.value, 360f, 700f, AppMotion.Easing.Enter)
                        scaleX = 0.86f + 0.14f * t
                        scaleY = scaleX
                    },
                    size = 96.dp,
                )
                BasicText(
                    text = stringResource(Res.string.splash_hoa_dang),
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .semantics { heading() }
                        .graphicsLayer { alpha = phase(elapsed.value, 560f, 860f, AppMotion.Easing.Enter) },
                    style = DisplayMedium.copy(color = c.textPrimary, textAlign = TextAlign.Center),
                )
                BasicText(
                    text = stringResource(Res.string.splash_lich_am_le_viet_tu_tap),
                    modifier = Modifier
                        .width(228.dp)
                        .padding(top = 16.dp)
                        .graphicsLayer { alpha = phase(elapsed.value, 680f, 960f, AppMotion.Easing.Enter) },
                    style = BodyMediumSemiBold.copy(color = c.textMuted, textAlign = TextAlign.Center),
                )
            }
        }
    }
}

private fun Modifier.bloom(elapsedMillis: () -> Float): Modifier = graphicsLayer {
    val t = phase(elapsedMillis(), 0f, 600f, AppMotion.Easing.Enter)
    alpha = t
    translationY = (1f - t) * 40.dp.toPx()
    scaleX = 0.55f + 0.45f * t
    scaleY = scaleX
}

private fun phase(elapsedMillis: Float, startMillis: Float, endMillis: Float, easing: Easing): Float =
    easing.transform(((elapsedMillis - startMillis) / (endMillis - startMillis)).coerceIn(0f, 1f))

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SplashContentPreview() {
    Theme { SplashContent(onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SplashContentDarkPreview() {
    Theme(isDark = true) { SplashContent(onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun SplashContentLargeFontPreview() {
    Theme { SplashContent(onIntent = {}) }
}
