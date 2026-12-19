package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha80
import kotlin.math.roundToInt

@Composable
fun AppSwitch(
    isChecked: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val progress = animateFloatAsState(
        targetValue = if (isChecked) 1f else 0f,
        animationSpec = motionSpec(
            level = LocalMotionLevel.current,
            full = tween(AppMotion.DurationMillis.Quick, easing = AppMotion.Easing.Standard),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "SwitchProgress",
    )

    Box(modifier = modifier.size(width = 52.dp, height = 32.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape16dp)
                .background(c.switchOffTrack)
                .border(1.2.dp, c.switchOffBorder, RoundedCornerShape16dp)
                .innerShadow(
                    shape = RoundedCornerShape16dp,
                    shadow = Shadow(
                        radius = 3.dp,
                        color = c.switchOffShadow,
                        offset = DpOffset(0.dp, 1.dp),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = progress.value }
                .dropShadow(
                    shape = RoundedCornerShape16dp,
                    shadow = Shadow(radius = 10.dp, color = c.primaryShadow, offset = DpOffset(0.dp, 4.dp)),
                )
                .clip(RoundedCornerShape16dp)
                .background(
                    Brush.verticalGradient(
                        0f to c.primaryGradientTop,
                        0.52f to c.primaryMain,
                        1f to c.primaryGradientBottom,
                    ),
                )
                .innerShadow(
                    shape = RoundedCornerShape16dp,
                    shadow = Shadow(radius = 1.dp, color = WhiteAlpha80, offset = DpOffset(0.dp, 1.dp)),
                )
                .appGoldRim(RoundedCornerShape16dp, 1.2.dp),
        )
        Box(
            modifier = Modifier
                .offset { IntOffset((3.dp + 20.dp * progress.value).roundToPx(), 3.dp.roundToPx()) }
                .size(24.dp)
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(radius = 5.dp, color = c.switchKnobShadow, offset = DpOffset(0.dp, 2.dp)),
                )
                .background(
                    Brush.verticalGradient(0f to c.switchKnobTop, 1f to c.switchKnobBottom),
                    CircleShape,
                )
                .border(1.dp, c.switchKnobBorder, CircleShape),
        )
    }
}

@Composable
private fun AppSwitchSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppSwitch(isChecked = true)
        AppSwitch(isChecked = false)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppSwitchPreview() {
    AppPreviewBox { AppSwitchSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSwitchLargeFontPreview() {
    AppPreviewBox { AppSwitchSamples() }
}
