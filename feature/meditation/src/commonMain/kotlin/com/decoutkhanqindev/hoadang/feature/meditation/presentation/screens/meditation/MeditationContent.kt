package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.timerText
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIncense
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pause
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_x
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlueC9D8F0Alpha14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DarkAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number72
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha35
import com.decoutkhanqindev.hoadang.core.ui.NightBackdrop
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.components.EndMeditationSheet
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end_only_status
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end_session
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_status
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_pause
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_paused
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_remaining_a11y
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_remaining_burned
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_remaining_paused
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_resume
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_session_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MeditationContent(
    state: MeditationState,
    onIntent: (MeditationIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalAppColors provides DarkAppColors) {
        val c = LocalAppColors.current
        val motionLevel = LocalMotionLevel.current
        val dim = remember { Animatable(0f) }

        LaunchedEffect(Unit) {
            dim.animateTo(
                targetValue = 0.3f,
                animationSpec = motionSpec(
                    level = motionLevel,
                    full = tween(AppMotion.DurationMillis.Calm, easing = AppMotion.Easing.Calm),
                    reduced = tween(AppMotion.DurationMillis.Quick),
                ),
            )
        }

        Box(modifier = modifier.fillMaxSize()) {
            NightBackdrop(dim = { dim.value })
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .appBlurSource(zIndex = 1f)
                    .windowInsetsPadding(WindowInsets.systemBars),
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
                        contentDescription = stringResource(Res.string.meditation_end_session),
                        onClick = { onIntent(MeditationIntent.ShowEndConfirm) },
                        tint = c.nightText,
                    )
                    if (!state.isLoading) {
                        BasicText(
                            text = stringResource(Res.string.meditation_session_title, state.plannedMinutes),
                            color = { c.nightText },
                            style = BodyLargeSemiBold,
                            modifier = Modifier.padding(start = 2.dp),
                        )
                    }
                }
                if (!state.isLoading) {
                    SessionBody(state = state, onIntent = onIntent)
                }
            }
            EndMeditationSheet(
                isVisible = state.showEndConfirm,
                elapsedSeconds = state.elapsedSeconds,
                onResume = { onIntent(MeditationIntent.DismissEndConfirm) },
                onEnd = { onIntent(MeditationIntent.ConfirmEndMeditation) },
            )
        }
    }
}

@Composable
private fun ColumnScope.SessionBody(
    state: MeditationState,
    onIntent: (MeditationIntent) -> Unit,
) {
    val c = LocalAppColors.current
    val timeAlpha = animateFloatAsState(
        targetValue = if (state.isPaused) 0.55f else 1f,
        animationSpec = motionSpec(level = LocalMotionLevel.current, full = tween(300), reduced = tween(150)),
        label = "MeditationTimeAlpha",
    )
    val elapsedMinutes = state.elapsedSeconds / 60
    val elapsedSeconds = state.elapsedSeconds % 60
    val remainingA11y = stringResource(Res.string.meditation_remaining_a11y, (state.remainingSeconds + 59) / 60)

    Column(
        modifier = Modifier
            .padding(top = 20.dp)
            .graphicsLayer { alpha = timeAlpha.value }
            .clearAndSetSemantics {
                contentDescription = remainingA11y
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(text = timerText(state.remainingSeconds), color = { c.nightText }, style = Number72)
        BasicText(
            text = if (state.isPaused) {
                stringResource(Res.string.meditation_remaining_paused, elapsedMinutes, elapsedSeconds)
            } else {
                stringResource(Res.string.meditation_remaining_burned, elapsedMinutes, elapsedSeconds)
            },
            color = { NightDDE5F2Alpha78 },
            style = BodySmall.copy(textAlign = TextAlign.Center),
            modifier = Modifier.padding(horizontal = 24.dp),
        )
    }
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AppIncense(
            burnedFraction = { state.burnedFraction },
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(300f / 420f),
            isBurning = !state.isPaused,
            isLit = !state.isTimeUp,
        )
    }
    if (state.isPaused) {
        BasicText(
            text = stringResource(Res.string.meditation_paused),
            color = { c.nightText },
            style = BodySmallSemiBold.copy(textAlign = TextAlign.Center),
            modifier = Modifier.padding(start = 24.dp, top = 4.dp, end = 24.dp),
        )
    } else {
        BasicText(
            text = state.intervalMinutes?.let { stringResource(Res.string.meditation_interval_status, it) }
                ?: stringResource(Res.string.meditation_end_only_status),
            color = { NightDDE5F2Alpha78 },
            style = BodySmall.copy(textAlign = TextAlign.Center),
            modifier = Modifier.padding(start = 24.dp, top = 4.dp, end = 24.dp),
        )
    }
    PauseButton(
        isPaused = state.isPaused,
        onClick = { onIntent(if (state.isPaused) MeditationIntent.ResumeMeditation else MeditationIntent.PauseMeditation) },
        modifier = Modifier.padding(top = 14.dp),
    )
    AppTextButton(
        text = stringResource(Res.string.meditation_end),
        onClick = { onIntent(MeditationIntent.ShowEndConfirm) },
        modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
        color = c.nightText,
    )
}

@Composable
private fun PauseButton(
    isPaused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val label = stringResource(if (isPaused) Res.string.meditation_resume else Res.string.meditation_pause)
    val icon = painterResource(if (isPaused) DesignRes.drawable.ic_play else DesignRes.drawable.ic_pause)

    Spacer(
        modifier = modifier
            .size(76.dp)
            .appGlass(
                shape = CircleShape,
                fill = BlueC9D8F0Alpha14,
                isBlurred = false,
                borderColor = WhiteAlpha35,
            )
            .onClick(shape = CircleShape, action = onClick)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .padding(22.dp)
            .drawIcon(icon) { c.nightText },
    )
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationContentPreview() {
    Theme(isDark = false) {
        MeditationContent(state = previewMeditationState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationContentPausedPreview() {
    Theme(isDark = false) {
        MeditationContent(state = previewMeditationState(isPaused = true), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MeditationContentLargeFontPreview() {
    Theme(isDark = true) {
        MeditationContent(state = previewMeditationState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationContentEndConfirmPreview() {
    Theme(isDark = false) {
        MeditationContent(state = previewMeditationState().copy(showEndConfirm = true), onIntent = {})
    }
}

private fun previewMeditationState(isPaused: Boolean = false) = MeditationState(
    isLoading = false,
    plannedSeconds = 1_200,
    remainingSeconds = 872,
    elapsedSeconds = 328,
    intervalMinutes = 5,
    isPaused = isPaused,
)
