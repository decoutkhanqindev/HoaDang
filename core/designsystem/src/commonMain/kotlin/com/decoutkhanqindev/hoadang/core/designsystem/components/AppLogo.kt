package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1F4E9E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue4A74BD
import com.decoutkhanqindev.hoadang.core.designsystem.theme.FlameF5B041
import com.decoutkhanqindev.hoadang.core.designsystem.theme.FlameFFF3D1
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GlowFFC860Alpha30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RedC62828
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24Percent
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha06
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha18
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha95
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val lotus = painterResource(Res.drawable.ill_lotus)

    Spacer(
        modifier = modifier
            .size(size)
            .dropShadow(
                shape = RoundedCornerShape24Percent,
                shadow = Shadow(
                    radius = size * 0.2f,
                    color = Scrim0F141EAlpha18,
                    offset = DpOffset(0.dp, maxOf(1.dp, size * 0.06f)),
                ),
            )
            .clip(RoundedCornerShape24Percent)
            .background(White)
            .drawWithCache {
                val side = this.size.minDimension
                val band = side * 0.3f
                val hole = maxOf(2.dp.toPx(), side * 0.085f)
                val holeOffset = side * 0.12f + hole / 2
                val lotusSize = side * 0.66f
                val lotusLeft = (side - lotusSize) / 2
                val lotusTop = band + (side - band - lotusSize) / 2 + side * 0.03f
                val bandBrush = Brush.verticalGradient(listOf(Blue4A74BD, Blue1F4E9E), endY = band)
                val flame = Path().apply {
                    moveTo(100f, 52f)
                    cubicTo(117f, 75f, 117f, 100f, 100f, 113f)
                    cubicTo(83f, 100f, 83f, 75f, 100f, 52f)
                    close()
                }
                val core = Path().apply {
                    moveTo(100f, 74f)
                    cubicTo(108f, 86f, 108f, 100f, 100f, 106f)
                    cubicTo(92f, 100f, 92f, 86f, 100f, 74f)
                    close()
                }

                onDrawBehind {
                    drawRect(bandBrush, size = Size(side, band))
                    drawCircle(White, hole / 2, Offset(side / 2 - holeOffset, band / 2))
                    drawCircle(White, hole / 2, Offset(side / 2 + holeOffset, band / 2))
                    translate(lotusLeft, lotusTop) {
                        with(lotus) {
                            draw(Size(lotusSize, lotusSize), colorFilter = ColorFilter.tint(RedC62828))
                        }
                        scale(lotusSize / 200f, lotusSize / 200f, pivot = Offset.Zero) {
                            drawCircle(GlowFFC860Alpha30, radius = 30f, center = Offset(100f, 92f))
                            drawPath(flame, FlameF5B041)
                            drawPath(flame, WhiteAlpha95, style = Stroke(3f))
                            drawPath(core, FlameFFF3D1)
                        }
                    }
                }
            }
            .border(1.dp, Scrim0F141EAlpha06, RoundedCornerShape24Percent),
    )
}

@Composable
private fun AppLogoSamples() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo()
        AppLogo(size = 96.dp)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppLogoPreview() {
    AppPreviewBox { AppLogoSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppLogoDarkPreview() {
    AppPreviewBox(isDark = true) { AppLogoSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppLogoLargeFontPreview() {
    AppPreviewBox { AppLogoSamples() }
}
