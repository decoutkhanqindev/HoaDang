package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppMoonMark(
    size: Dp,
    color: Color,
    isFull: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(size)
            .then(
                if (isFull) {
                    Modifier.background(color, CircleShape)
                } else {
                    Modifier.border(1.5.dp, color, CircleShape)
                },
            ),
    )
}
