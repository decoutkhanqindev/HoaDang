package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_x
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlueC9D8F0Alpha14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DarkAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number100
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha28
import com.decoutkhanqindev.hoadang.core.ui.NightBackdrop
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_cancel
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_prepare_bell_note
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_prepare_posture
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_prepare_title
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_seconds_unit
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_skip
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MeditationPrepareContent(
    state: MeditationPrepareState,
    onIntent: (MeditationPrepareIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalAppColors provides DarkAppColors) {
        val c = LocalAppColors.current

        Box(modifier = modifier.fillMaxSize()) {
            NightBackdrop()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIconButton(
                        icon = DesignRes.drawable.ic_x,
                        contentDescription = stringResource(Res.string.meditation_cancel),
                        onClick = { onIntent(MeditationPrepareIntent.NavigateBack) },
                        tint = c.nightText,
                    )
                    BasicText(
                        text = stringResource(Res.string.meditation_prepare_title),
                        color = { c.nightText },
                        style = BodyLargeSemiBold,
                        modifier = Modifier.padding(start = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.height(174.dp))
                Countdown(secondsLeft = state.secondsLeft)
                BasicText(
                    text = stringResource(Res.string.meditation_prepare_posture),
                    color = { c.nightText },
                    style = HeadlineMedium.copy(textAlign = TextAlign.Center),
                    modifier = Modifier.padding(start = 30.dp, top = 50.dp, end = 30.dp),
                )
                BasicText(
                    text = stringResource(Res.string.meditation_prepare_bell_note),
                    color = { NightDDE5F2Alpha78 },
                    style = BodySmall.copy(textAlign = TextAlign.Center),
                    modifier = Modifier.padding(start = 30.dp, top = 10.dp, end = 30.dp),
                )
                Spacer(modifier = Modifier.weight(1f).height(32.dp))
                AppTextButton(
                    text = stringResource(Res.string.meditation_skip),
                    onClick = { onIntent(MeditationPrepareIntent.NavigateToMeditation) },
                    modifier = Modifier.padding(bottom = 32.dp),
                    color = c.nightText,
                )
            }
        }
    }
}

@Composable
private fun Countdown(secondsLeft: Int) {
    val c = LocalAppColors.current
    val unit = stringResource(Res.string.meditation_seconds_unit)

    Column(
        modifier = Modifier
            .size(200.dp)
            .appGlass(
                shape = CircleShape,
                fill = BlueC9D8F0Alpha14,
                isBlurred = false,
                borderColor = WhiteAlpha28,
            )
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Crossfade(
            targetState = secondsLeft,
            animationSpec = if (LocalMotionLevel.current == MotionLevel.FULL) tween(300, easing = AppMotion.Easing.Calm) else snap(),
            label = "PrepareCountdown",
        ) { seconds ->
            BasicText(text = seconds.toString(), color = { c.nightText }, style = Number100)
        }
        BasicText(text = unit, color = { NightDDE5F2Alpha78 }, style = BodySmall)
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationPrepareContentPreview() {
    Theme(isDark = false) {
        MeditationPrepareContent(state = MeditationPrepareState(secondsLeft = 7), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MeditationPrepareContentLargeFontPreview() {
    Theme(isDark = true) {
        MeditationPrepareContent(state = MeditationPrepareState(secondsLeft = 7), onIntent = {})
    }
}
