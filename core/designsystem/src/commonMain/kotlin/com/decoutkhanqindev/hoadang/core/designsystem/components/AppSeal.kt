package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.scaleToFit
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape12dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape9dp

@Composable
fun AppSeal(
    size: Dp,
    modifier: Modifier = Modifier,
    tint: AppGlassTint = AppGlassTint.RED,
    isStamped: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalAppColors.current
    val level = LocalMotionLevel.current
    val isSmall = size < 40.dp
    val shape = if (isSmall) RoundedCornerShape9dp else RoundedCornerShape12dp
    val innerRadius = if (isSmall) 6.dp else 8.dp
    val outerColor = if (tint == AppGlassTint.RED) c.sealRedBorder else c.sealPrimaryBorder
    val innerColor = if (tint == AppGlassTint.RED) c.sealRedInner else c.sealPrimaryInner
    val stamp = remember { Animatable(1f) }
    var lastStamped by remember { mutableStateOf(isStamped) }

    LaunchedEffect(isStamped) {
        if (isStamped && !lastStamped && level != MotionLevel.MINIMAL) {
            stamp.snapTo(0f)
            stamp.animateTo(1f, tween(200, easing = AppMotion.Easing.Enter))
        }
        lastStamped = isStamped
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val progress = stamp.value
                val scale = 1.3f - 0.3f * progress
                scaleX = scale
                scaleY = scale
                alpha = progress
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .appGlass(shape = shape, tint = tint, blurRadius = 10.dp, hasShadow = !isSmall)
            .border(2.dp, outerColor, shape)
            .drawWithCache {
                val inset = 3.dp.toPx()
                val topLeft = Offset(inset, inset)
                val inner = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                val radius = CornerRadius(innerRadius.toPx())
                val stroke = Stroke(1.dp.toPx())
                onDrawBehind {
                    drawRoundRect(color = innerColor, topLeft = topLeft, size = inner, cornerRadius = radius, style = stroke)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .scaleToFit(),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
private fun AppSealSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppSeal(size = 58.dp) {
            Text(text = "12", color = LocalAppColors.current.accentRedDeep, style = HeadlineSmall)
        }
        AppSeal(size = 58.dp, tint = AppGlassTint.PRIMARY) {
            Text(text = "45", color = LocalAppColors.current.primaryDeep, style = HeadlineSmall)
        }
        AppSeal(size = 28.dp) {}
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppSealPreview() {
    AppPreviewBox { AppSealSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppSealDarkPreview() {
    AppPreviewBox(isDark = true) { AppSealSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSealLargeFontPreview() {
    AppPreviewBox { AppSealSamples() }
}
