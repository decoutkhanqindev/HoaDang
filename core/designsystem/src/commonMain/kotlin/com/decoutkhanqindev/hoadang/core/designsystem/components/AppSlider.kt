package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.KnobEEF2F8
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha25
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha95
import kotlin.math.roundToInt

@Composable
fun AppSlider(
    value: () -> Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    step: Int = 1,
    stateDescription: String? = null,
    isEnabled: Boolean = true,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentValue by rememberUpdatedState(value)
    val current = value().coerceIn(valueRange)
    val span = (valueRange.last - valueRange.first).coerceAtLeast(1)
    val stepSize = step.coerceAtLeast(1)
    val fraction = (current - valueRange.first).toFloat() / span

    fun snapToStep(raw: Float): Int {
        val steps = ((raw - valueRange.first) / stepSize).roundToInt()
        return (valueRange.first + steps * stepSize).coerceIn(valueRange)
    }

    fun commit(next: Int) {
        if (next != currentValue()) {
            haptic(HapticToken.TICK)
            currentOnValueChange(next)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .dimmed(!isEnabled)
            .then(
                if (isEnabled) {
                    Modifier.pointerInput(valueRange, stepSize) {
                        val thumb = 13.dp.toPx()
                        fun valueAt(x: Float): Int {
                            val usable = (size.width - thumb * 2).coerceAtLeast(1f)
                            val ratio = ((x - thumb) / usable).coerceIn(0f, 1f)
                            return snapToStep(valueRange.first + ratio * span)
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            commit(valueAt(down.position.x))
                            horizontalDrag(down.id) { change ->
                                commit(valueAt(change.position.x))
                                change.consume()
                            }
                        }
                    }
                } else {
                    Modifier
                },
            )
            .semantics {
                this.contentDescription = contentDescription
                if (stateDescription != null) this.stateDescription = stateDescription
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = current.toFloat(),
                    range = valueRange.first.toFloat()..valueRange.last.toFloat(),
                    steps = (span / stepSize - 1).coerceAtLeast(0),
                )
                if (isEnabled) {
                    setProgress { target ->
                        commit(snapToStep(target))
                        true
                    }
                } else {
                    disabled()
                }
            }
            .drawBehind {
                val thumb = 13.dp.toPx()
                val trackHeight = 6.dp.toPx()
                val top = (size.height - trackHeight) / 2
                val radius = CornerRadius(trackHeight / 2)
                val filled = thumb + (size.width - thumb * 2) * fraction
                drawRoundRect(c.sliderTrack, Offset(0f, top), Size(size.width, trackHeight), radius)
                drawRoundRect(
                    color = c.sliderTrackBorder,
                    topLeft = Offset(0f, top),
                    size = Size(size.width, trackHeight),
                    cornerRadius = radius,
                    style = Stroke(1.dp.toPx()),
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(c.primaryLight, c.primaryMain), endX = filled),
                    topLeft = Offset(0f, top),
                    size = Size(filled, trackHeight),
                    cornerRadius = radius,
                )
            },
    ) {
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val thumb = 26.dp.roundToPx()
                    val placeable = measurable.measure(Constraints.fixed(thumb, thumb))
                    val x = ((constraints.maxWidth - thumb) * fraction).roundToInt()
                    layout(constraints.maxWidth, thumb) { placeable.placeRelative(x, 0) }
                }
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(radius = 8.dp, color = Scrim0F141EAlpha25, offset = DpOffset(0.dp, 3.dp)),
                )
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(radius = 0.dp, spread = 1.dp, color = c.sliderThumbRing),
                )
                .background(Brush.verticalGradient(0f to White, 1f to KnobEEF2F8), CircleShape)
                .border(1.dp, WhiteAlpha95, CircleShape),
        )
    }
}

@Composable
private fun AppSliderSamples() {
    AppSlider(value = { 70 }, valueRange = 0..100, onValueChange = {}, contentDescription = "Âm lượng")
    AppSlider(value = { 20 }, valueRange = 0..100, onValueChange = {}, contentDescription = "Âm lượng", isEnabled = false)
}

@Preview(widthDp = 360)
@Composable
private fun AppSliderPreview() {
    AppPreviewBox { AppSliderSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppSliderDarkPreview() {
    AppPreviewBox(isDark = true) { AppSliderSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSliderLargeFontPreview() {
    AppPreviewBox { AppSliderSamples() }
}
