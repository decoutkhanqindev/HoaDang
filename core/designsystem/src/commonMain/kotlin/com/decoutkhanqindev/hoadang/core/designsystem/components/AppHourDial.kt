package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hour_dial_description
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hour_dial_description_no_current
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AntherFFD866
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1B448C
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue3F6FC4
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue9DB9EC
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GlowF6A93B
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GlowF6A93BAlpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Pod9AA645Alpha80
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PodC3CC72
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PodE0C25A
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PodEEF0B8
import com.decoutkhanqindev.hoadang.core.designsystem.theme.StamenEE9A2E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.StamenF4B43C
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha50
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha70
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha85
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AppHourDial(
    labels: List<String>,
    goodHourIndexes: Set<Int>,
    currentHourIndex: Int?,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
) {
    val c = LocalAppColors.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = Number14
    val goodLabels = labels.filterIndexed { index, _ -> index in goodHourIndexes }.joinToString(", ")
    val currentLabel = currentHourIndex?.let { labels.getOrNull(it) }
    val description = if (currentLabel != null) {
        stringResource(Res.string.hour_dial_description, goodLabels, currentLabel)
    } else {
        stringResource(Res.string.hour_dial_description_no_current, goodLabels)
    }

    Spacer(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
            .drawWithCache {
                val side = this.size.minDimension
                val unit = 1.dp.toPx()
                val center = side / 2
                val pivot = Offset(center, center)
                val r0 = side * 0.16f
                val r1 = side * 0.49f
                val hw = side * 0.135f
                val rb = r0 * 0.5f
                val petal = Path().apply {
                    moveTo(center, center - rb)
                    cubicTo(
                        center + hw * 1.05f, center - r0 - hw * 0.5f,
                        center + hw * 0.9f, center - r1 + hw * 0.9f,
                        center, center - r1,
                    )
                    cubicTo(
                        center - hw * 0.9f, center - r1 + hw * 0.9f,
                        center - hw * 1.05f, center - r0 - hw * 0.5f,
                        center, center - rb,
                    )
                    close()
                }
                val veins = Path().apply {
                    for (sign in intArrayOf(-1, 1)) {
                        moveTo(center + sign * 2 * unit, center - r0 - 4 * unit)
                        quadraticTo(
                            center + sign * hw * 0.55f, center - (r0 + r1) / 2,
                            center + sign * hw * 0.2f, center - r1 + 6 * unit,
                        )
                    }
                }
                val petalStart = Offset(center, center - r0)
                val petalEnd = Offset(center, center - r1)
                val onFill = Brush.linearGradient(
                    0f to Blue9DB9EC, 0.35f to Blue3F6FC4, 1f to Blue1B448C,
                    start = petalStart,
                    end = petalEnd,
                )
                val offFill = Brush.linearGradient(
                    0f to c.dialOffFillStart, 0.6f to c.dialOffFillMid, 1f to c.dialOffFillEnd,
                    start = petalStart,
                    end = petalEnd,
                )
                val ribFill = Brush.linearGradient(
                    0f to WhiteAlpha00, 0.5f to WhiteAlpha50, 1f to WhiteAlpha00,
                    start = petalStart,
                    end = petalEnd,
                )
                val ribStart = Offset(center, center - r0 - 3 * unit)
                val ribEnd = Offset(center, center - r1 + 8 * unit)
                val ribWidth = maxOf(1.2f * unit, side * 0.012f)
                val ri = r0 * 1.32f
                val iw = hw * 0.62f
                val innerPetal = Path().apply {
                    moveTo(center, center - r0 * 0.3f)
                    cubicTo(
                        center + iw, center - r0 * 0.55f,
                        center + iw * 0.85f, center - ri + iw * 0.6f,
                        center, center - ri,
                    )
                    cubicTo(
                        center - iw * 0.85f, center - ri + iw * 0.6f,
                        center - iw, center - r0 * 0.55f,
                        center, center - r0 * 0.3f,
                    )
                    close()
                }
                val innerFill = Brush.linearGradient(
                    listOf(c.dialInnerFillStart, c.dialInnerFillEnd),
                    start = Offset(center, center - r0 * 0.3f),
                    end = Offset(center, center - ri),
                )
                val glow = Brush.radialGradient(
                    0.35f to GlowF6A93B, 1f to GlowF6A93BAlpha00,
                    center = pivot,
                    radius = r0 * 0.95f,
                )
                val stamenWidth = side * 0.011f
                val evenStamens = Path()
                val oddStamens = Path()
                val anthers = Path()
                repeat(30) { index ->
                    val angle = 2 * PI * index / 30
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()
                    val tip = r0 * (0.74f + 0.06f * (index % 3))
                    val stamens = if (index % 2 == 0) evenStamens else oddStamens
                    stamens.moveTo(center + r0 * 0.34f * cosA, center + r0 * 0.34f * sinA)
                    stamens.lineTo(center + tip * cosA, center + tip * sinA)
                    anthers.addOval(Rect(Offset(center + tip * cosA, center + tip * sinA), stamenWidth))
                }
                val podFill = Brush.radialGradient(
                    listOf(PodEEF0B8, PodC3CC72),
                    center = Offset(center - 2 * unit, center - 3 * unit),
                    radius = r0,
                )
                val podRadius = r0 * 0.36f
                val seeds = Path().apply {
                    repeat(5) { index ->
                        val angle = 2 * PI * index / 5 + 0.4
                        val seedCenter = Offset(
                            center + r0 * 0.17f * cos(angle).toFloat(),
                            center + r0 * 0.17f * sin(angle).toFloat(),
                        )
                        addOval(Rect(seedCenter, side * 0.008f))
                    }
                }
                val veinStroke = Stroke(0.6f * unit, cap = StrokeCap.Round)
                val edgeStroke = Stroke(unit)
                val currentStroke = Stroke(2.4f * unit)
                val fineStroke = Stroke(0.8f * unit)
                val stamenStroke = Stroke(stamenWidth, cap = StrokeCap.Round)
                val labelRadius = (r0 + r1) / 2 + side * 0.02f
                val labelMaxWidth = side * 0.25f
                val labelMaxHeight = side * 0.12f
                val labelBandTop = center - labelRadius - labelMaxHeight / 2
                val labelBandBottom = center - labelRadius + labelMaxHeight / 2
                val layouts = labels.mapIndexed { index, label ->
                    textMeasurer.measure(
                        text = label,
                        style = labelStyle.copy(
                            color = if (index in goodHourIndexes) White else c.dialOffLabel,
                        ),
                    )
                }

                onDrawBehind {
                    labels.indices.forEach { index ->
                        val isGood = index in goodHourIndexes
                        val isCurrent = index == currentHourIndex
                        rotate(degrees = index * 30f, pivot = pivot) {
                            drawPath(petal, if (isGood) onFill else offFill)
                            clipRect(top = labelBandTop, bottom = labelBandBottom, clipOp = ClipOp.Difference) {
                                drawPath(veins, if (isGood) WhiteAlpha35 else c.dialOffVein, style = veinStroke)
                                drawLine(ribFill, ribStart, ribEnd, strokeWidth = ribWidth, cap = StrokeCap.Round)
                            }
                            drawPath(
                                path = petal,
                                color = when {
                                    isCurrent -> c.accentRed
                                    isGood -> WhiteAlpha70
                                    else -> c.dialOffEdge
                                },
                                style = if (isCurrent) currentStroke else edgeStroke,
                            )
                        }
                    }
                    repeat(12) { index ->
                        rotate(degrees = index * 30f + 15f, pivot = pivot) {
                            drawPath(innerPetal, innerFill)
                            drawPath(innerPetal, WhiteAlpha85, style = fineStroke)
                        }
                    }
                    drawCircle(glow, radius = r0 * 0.95f, center = pivot)
                    drawPath(oddStamens, StamenEE9A2E, style = stamenStroke)
                    drawPath(evenStamens, StamenF4B43C, style = stamenStroke)
                    drawPath(anthers, AntherFFD866)
                    drawCircle(podFill, radius = podRadius, center = pivot)
                    drawCircle(PodE0C25A, radius = podRadius, center = pivot, style = fineStroke)
                    drawPath(seeds, Pod9AA645Alpha80)
                    layouts.forEachIndexed { index, layout ->
                        val angle = index * 30.0 * PI / 180.0
                        val x = center + labelRadius * sin(angle).toFloat()
                        val y = center - labelRadius * cos(angle).toFloat()
                        val fit = minOf(
                            1f,
                            labelMaxWidth / layout.size.width.coerceAtLeast(1),
                            labelMaxHeight / layout.size.height.coerceAtLeast(1),
                        )
                        scale(scale = fit, pivot = Offset(x, y)) {
                            drawText(
                                textLayoutResult = layout,
                                topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f),
                            )
                        }
                    }
                }
            },
    )
}

@Composable
private fun AppHourDialSamples() {
    AppHourDial(
        labels = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"),
        goodHourIndexes = setOf(0, 1, 3, 6, 8, 9),
        currentHourIndex = 3,
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppHourDialPreview() {
    AppPreviewBox { AppHourDialSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppHourDialDarkPreview() {
    AppPreviewBox(isDark = true) { AppHourDialSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppHourDialLargeFontPreview() {
    AppPreviewBox { AppHourDialSamples() }
}
