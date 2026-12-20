package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldEFD06E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha80
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown5C4A1EAlpha08
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown5C4A1EAlpha14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LotusFBECE4Alpha97
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LotusF8E5DCAlpha96
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LotusF4DED3Alpha95
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.HazeBlurStyle
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHazeState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun AppColors.primaryBrush(): Brush = Brush.verticalGradient(0f to primaryGradientTop, 0.52f to primaryMain, 1f to primaryGradientBottom)

fun AppColors.goldRimBrush(size: Size): Brush {
    val angle = 155.0 * PI / 180.0
    val dirX = sin(angle).toFloat()
    val dirY = -cos(angle).toFloat()
    val halfLength = (abs(size.width * dirX) + abs(size.height * dirY)) / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    return Brush.linearGradient(
        0f to goldLight,
        0.38f to goldMid,
        0.58f to GoldEFD06E,
        1f to goldDeep,
        start = center - Offset(dirX, dirY) * halfLength,
        end = center + Offset(dirX, dirY) * halfLength,
    )
}

@Composable
fun Modifier.appGoldRim(
    shape: Shape,
    width: Dp,
): Modifier {
    val c = LocalAppColors.current

    return drawWithCache {
        val strokeWidth = width.toPx()
        val inset = strokeWidth / 2f
        val brush = c.goldRimBrush(size)
        val outline = shape.createOutline(Size(size.width - strokeWidth, size.height - strokeWidth), layoutDirection, this)
        val stroke = Stroke(strokeWidth)

        onDrawBehind {
            translate(inset, inset) { drawOutline(outline, brush, style = stroke) }
        }
    }
}

@Composable
fun Modifier.appGlass(
    shape: Shape = RoundedCornerShape18dp,
    fill: Color = LocalAppColors.current.glass40,
    tint: AppGlassTint? = null,
    isBlurred: Boolean = true,
    blurRadius: Dp = 14.dp,
    hasShadow: Boolean = true,
    borderColor: Color = LocalAppColors.current.glassBorder,
    isFramed: Boolean = false,
): Modifier {
    val c = LocalAppColors.current
    val hazeState = LocalHazeState.current
    val isBlurEnabled = HazeBlurDefaults.isBlurEnabledByDefault()
    val actualFill = if (isBlurred && !isBlurEnabled) c.glassOpaque else fill

    return this
        .then(
            if (hasShadow) {
                Modifier.dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = if (isFramed) 26.dp else 22.dp,
                        color = if (isFramed) Brown5C4A1EAlpha14 else c.glassShadow,
                        offset = DpOffset(0.dp, if (isFramed) 10.dp else 8.dp),
                    ),
                ).dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = 2.dp,
                        color = Brown5C4A1EAlpha08,
                        offset = DpOffset(0.dp, 1.dp),
                    ),
                )
            } else Modifier
        )
        .clip(shape)
        .then(
            if (isBlurred && hazeState != null && isBlurEnabled) {
                Modifier.hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style = remember(blurRadius) {
                        HazeBlurStyle { blurRadius(blurRadius) }
                    },
                )
            } else Modifier
        )
        .background(actualFill)
        .then(
            if (tint == null) {
                Modifier.background(
                    Brush.verticalGradient(
                        0f to c.glassSheen,
                        1f to Color.Transparent,
                    )
                )
            } else {
                val (top, bottom) = when (tint) {
                    AppGlassTint.PRIMARY -> c.glassTintPrimaryTop to c.glassTintPrimaryBottom
                    AppGlassTint.RED -> c.glassTintRedTop to c.glassTintRedBottom
                }
                Modifier.background(
                    Brush.verticalGradient(
                        0f to top,
                        1f to bottom,
                    )
                )
            }
        )
        .innerShadow(
            shape = shape,
            shadow = Shadow(
                radius = 1.dp,
                color = c.glassHighlight,
                offset = DpOffset(0.dp, 1.dp),
            ),
        )
        .then(
            if (isFramed) {
                Modifier.appGoldRim(shape, 1.5.dp)
            } else {
                Modifier.border(1.dp, borderColor, shape)
            }
        )
}

@Composable
fun Modifier.appBlurSource(zIndex: Float = 0f, key: Any? = null): Modifier {
    val hazeState = LocalHazeState.current ?: return this
    return hazeSource(hazeState, zIndex, key)
}

@Composable
fun Modifier.appGlassPick(
    shape: Shape,
    isTinted: Boolean = false,
    isRose: Boolean = false,
): Modifier {
    val c = LocalAppColors.current
    val (top, mid, bottom) = when {
        isRose -> Triple(LotusFBECE4Alpha97, LotusF8E5DCAlpha96, LotusF4DED3Alpha95)
        isTinted -> Triple(c.pickPrimaryTop, c.pickPrimaryMid, c.pickPrimaryBottom)
        else -> Triple(c.pickTop, c.pickMid, c.pickBottom)
    }

    return this
        .dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = 12.dp,
                color = c.pickShadow,
                offset = DpOffset(0.dp, 4.dp),
            ),
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                0f to top,
                0.5f to mid,
                1f to bottom,
            )
        )
        .innerShadow(
            shape = shape,
            shadow = Shadow(
                radius = 1.dp,
                color = WhiteAlpha80,
                offset = DpOffset(0.dp, 1.dp),
            ),
        )
        .appGoldRim(shape, 1.2.dp)
}

@Composable
fun AppGlass(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape18dp,
    fill: Color = LocalAppColors.current.glass40,
    tint: AppGlassTint? = null,
    isBlurred: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.appGlass(
            shape = shape,
            fill = fill,
            tint = tint,
            isBlurred = isBlurred,
        ),
        content = content,
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppGlassPreview() {
    AppPreviewBox {
        AppGlass(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Thẻ giấy", color = LocalAppColors.current.textPrimary)
            }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppGlassLargeFontPreview() {
    AppPreviewBox {
        AppGlass(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Thẻ giấy", color = LocalAppColors.current.textPrimary)
            }
        }
    }
}
