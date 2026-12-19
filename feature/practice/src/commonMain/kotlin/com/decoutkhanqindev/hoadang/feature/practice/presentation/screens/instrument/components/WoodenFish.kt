package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3A1C08
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3C1C08Alpha45
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown462C14Alpha25
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown5A2D10
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown7A431D
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown87501F
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BrownB4733B
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BrownD69A5F
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BrownE0AD76
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamFFECCDAlpha32
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme

@Composable
fun WoodenFish(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(200.dp)
            .drawWithCache {
                val knobTop = CornerRadius(14.dp.toPx())
                val knobBottom = CornerRadius(6.dp.toPx())
                val knob = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(Offset(86.dp.toPx(), 32.dp.toPx()), Size(28.dp.toPx(), 20.dp.toPx())),
                            topLeft = knobTop,
                            topRight = knobTop,
                            bottomRight = knobBottom,
                            bottomLeft = knobBottom,
                        ),
                    )
                }
                val wood = Brush.radialGradient(
                    0f to BrownD69A5F,
                    1f to Brown87501F,
                    center = Offset(97.2.dp.toPx(), 38.dp.toPx()),
                    radius = 21.9.dp.toPx(),
                )
                onDrawBehind { drawPath(knob, wood) }
            },
    ) {
        Spacer(
            modifier = Modifier
                .offset(x = 22.dp, y = 46.dp)
                .size(width = 156.dp, height = 124.dp)
                .dropShadow(WoodenFishShape, Shadow(radius = 22.dp, color = Brown462C14Alpha25, offset = DpOffset(0.dp, 14.dp)))
                .clip(WoodenFishShape)
                .drawWithCache {
                    val wood = Brush.radialGradient(
                        0f to BrownE0AD76,
                        0.44f to BrownB4733B,
                        1f to Brown7A431D,
                        center = Offset(size.width * 0.34f, size.height * 0.28f),
                        radius = size.width * 0.874f,
                    )
                    onDrawBehind { drawRect(wood) }
                }
                .innerShadow(WoodenFishShape, Shadow(radius = 22.dp, color = Brown3C1C08Alpha45, offset = DpOffset((-8).dp, (-12).dp)))
                .drawWithCache {
                    val slitRect = Rect(Offset(20.dp.toPx(), 78.dp.toPx()), Size(116.dp.toPx(), 16.dp.toPx()))
                    val slitCorner = CornerRadius(58.dp.toPx(), 15.5.dp.toPx())
                    val slit = Path().apply {
                        addRoundRect(RoundRect(slitRect, bottomLeft = slitCorner, bottomRight = slitCorner))
                    }
                    val slitBrush = Brush.verticalGradient(
                        0f to Brown3A1C08,
                        1f to Brown5A2D10,
                        startY = slitRect.top,
                        endY = slitRect.bottom,
                    )
                    val shine = Rect(Offset(32.dp.toPx(), 20.dp.toPx()), Size(52.dp.toPx(), 18.dp.toPx()))
                    onDrawBehind {
                        rotate(-18f, pivot = shine.center) { drawOval(CreamFFECCDAlpha32, shine.topLeft, shine.size) }
                        drawPath(slit, slitBrush)
                    }
                },
        )
    }
}

private val WoodenFishShape = GenericShape { size, _ ->
    val top = CornerRadius(size.width * 0.5f, size.height * 0.54f)
    val bottom = CornerRadius(size.width * 0.46f, size.height * 0.46f)
    addRoundRect(RoundRect(Rect(Offset.Zero, size), topLeft = top, topRight = top, bottomRight = bottom, bottomLeft = bottom))
}

@Preview
@Composable
private fun WoodenFishPreview() {
    Theme { WoodenFish() }
}
