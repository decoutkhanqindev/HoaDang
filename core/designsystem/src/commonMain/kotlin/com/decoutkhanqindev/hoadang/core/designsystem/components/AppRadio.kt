package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha70

@Composable
fun AppRadio(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    if (isSelected) {
        Box(
            modifier = modifier
                .size(24.dp)
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(radius = 6.dp, color = c.primaryShadow, offset = DpOffset(0.dp, 2.dp)),
                )
                .background(Brush.verticalGradient(0f to c.primaryGradientTop, 1f to c.primaryGradientBottom), CircleShape)
                .border(1.dp, WhiteAlpha70, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(8.dp).background(White, CircleShape))
        }
    } else {
        Box(
            modifier = modifier
                .size(24.dp)
                .background(c.radioOffFill, CircleShape)
                .border(1.5.dp, c.radioOffBorder, CircleShape),
        )
    }
}

@Composable
private fun AppRadioSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppRadio(isSelected = true)
        AppRadio(isSelected = false)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRadioPreview() {
    AppPreviewBox { AppRadioSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppRadioDarkPreview() {
    AppPreviewBox(isDark = true) { AppRadioSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppRadioLargeFontPreview() {
    AppPreviewBox { AppRadioSamples() }
}
