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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.HazeBlurStyle
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHazeState

@Composable
fun Modifier.appGlass(
    shape: Shape = RoundedCornerShape18dp,
    fill: Color = LocalAppColors.current.glass40,
    tint: AppGlassTint? = null,
    isBlurred: Boolean = true,
    blurRadius: Dp = 18.dp,
    hasShadow: Boolean = true,
    borderColor: Color = LocalAppColors.current.glassBorder,
): Modifier {
    val c = LocalAppColors.current
    val hazeState = LocalHazeState.current
    val isBlurEnabled = HazeBlurDefaults.isBlurEnabledByDefault()

    return this
        .then(
            if (hasShadow) {
                Modifier.dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = 28.dp,
                        color = c.glassShadow,
                        offset = DpOffset(0.dp, 10.dp),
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
        .background(
            if (isBlurred && !isBlurEnabled) c.glassOpaque else fill
        )
        .then(
            if (tint == null) {
                Modifier.background(
                    Brush.verticalGradient(
                        0f to c.glassSheen,
                        0.6f to Color.Transparent,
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
        .border(1.dp, borderColor, shape)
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
): Modifier {
    val c = LocalAppColors.current
    val (top, mid, bottom) = if (isTinted) {
        Triple(c.pickPrimaryTop, c.pickPrimaryMid, c.pickPrimaryBottom)
    } else {
        Triple(c.pickTop, c.pickMid, c.pickBottom)
    }

    return this
        .dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = 16.dp,
                color = c.pickShadow,
                offset = DpOffset(0.dp, 6.dp),
            ),
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                0f to top,
                0.6f to mid,
                1f to bottom,
            )
        )
        .innerShadow(
            shape = shape,
            shadow = Shadow(
                radius = 1.dp,
                color = c.glassHighlight,
                offset = DpOffset(0.dp, 1.dp),
            ),
        )
        .border(1.dp, c.pickBorder, shape)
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
                Text("Kính mờ", color = LocalAppColors.current.textPrimary)
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppGlassDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppGlass(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Kính mờ", color = LocalAppColors.current.textPrimary)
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
                Text("Kính mờ", color = LocalAppColors.current.textPrimary)
            }
        }
    }
}
