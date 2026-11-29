package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number14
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
                val center = side / 2
                val r0 = side * 0.16f
                val r1 = side * 0.49f
                val hw = side * 0.135f
                val petal = Path().apply {
                    moveTo(center, center - r0)
                    cubicTo(
                        center + hw, center - r0 - hw * 0.6f,
                        center + hw * 0.9f, center - r1 + hw * 0.9f,
                        center, center - r1,
                    )
                    cubicTo(
                        center - hw * 0.9f, center - r1 + hw * 0.9f,
                        center - hw, center - r0 - hw * 0.6f,
                        center, center - r0,
                    )
                    close()
                }
                val thin = Stroke(1.2.dp.toPx())
                val thick = Stroke(2.4.dp.toPx())
                val labelRadius = (r0 + r1) / 2 + side * 0.02f
                val labelMaxWidth = side * 0.25f
                val labelMaxHeight = side * 0.12f
                val layouts = labels.mapIndexed { index, label ->
                    textMeasurer.measure(
                        text = label,
                        style = labelStyle.copy(
                            color = if (index in goodHourIndexes) c.inkOnPrimary else c.dialOffLabel,
                        ),
                    )
                }

                onDrawBehind {
                    labels.indices.forEach { index ->
                        val isGood = index in goodHourIndexes
                        val isCurrent = index == currentHourIndex
                        rotate(degrees = index * 30f, pivot = Offset(center, center)) {
                            drawPath(petal, if (isGood) c.dialOnFill else c.dialOffFill)
                            drawPath(
                                path = petal,
                                color = when {
                                    isCurrent -> c.accentRed
                                    isGood -> c.dialOnEdge
                                    else -> c.dialOffEdge
                                },
                                style = if (isCurrent) thick else thin,
                            )
                        }
                    }
                    drawCircle(c.dialCenterFill, radius = r0 - 3.dp.toPx(), center = Offset(center, center))
                    drawCircle(
                        color = c.dialCenterEdge,
                        radius = r0 - 3.dp.toPx(),
                        center = Offset(center, center),
                        style = Stroke(1.dp.toPx()),
                    )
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
