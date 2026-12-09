package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp

@Composable
fun AppPetalMark(
    width: Dp,
    height: Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(width = width, height = height)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.5f, 0f)
                    cubicTo(w * 0.9f, h * 0.25f, w * 0.9f, h * 0.667f, w * 0.5f, h)
                    cubicTo(w * 0.1f, h * 0.667f, w * 0.1f, h * 0.25f, w * 0.5f, 0f)
                    close()
                }
                onDrawBehind { drawPath(path = path, color = color) }
            },
    )
}
