package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme

@Composable
fun AppNightBackdrop(
    modifier: Modifier = Modifier,
    dim: () -> Float = { 0f },
) {
    val c = LocalAppColors.current

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .appBlurSource()
            .drawWithCache {
                val ground = Brush.radialGradient(
                    0f to c.nightGlow,
                    0.7f to c.nightGround,
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.height * 0.6f,
                )
                val moonRadius = 37.dp.toPx()
                val haloRadius = 70.dp.toPx()
                val moonCenter = Offset(size.width - 75.dp.toPx(), 251.dp.toPx())
                val halo = Brush.radialGradient(
                    0f to c.nightText,
                    0.5f to c.nightText,
                    1f to NightDDE5F2Alpha00,
                    center = moonCenter,
                    radius = haloRadius,
                )
                onDrawBehind {
                    drawRect(ground)
                    drawCircle(halo, radius = haloRadius, center = moonCenter, alpha = 0.18f)
                    drawCircle(c.nightText, radius = moonRadius, center = moonCenter, alpha = 0.9f)
                    val amount = dim()
                    if (amount > 0f) drawRect(c.nightGround, alpha = amount)
                }
            },
    )
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AppNightBackdropPreview() {
    Theme(isDark = false) { AppNightBackdrop() }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AppNightBackdropDimPreview() {
    Theme(isDark = true) { AppNightBackdrop(dim = { 0.3f }) }
}
