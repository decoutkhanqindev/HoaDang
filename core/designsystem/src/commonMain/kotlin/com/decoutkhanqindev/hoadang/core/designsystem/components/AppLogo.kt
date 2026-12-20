package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_app_mark
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3C3014Alpha22
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha25
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24Percent
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    Image(
        painter = painterResource(Res.drawable.ill_app_mark),
        contentDescription = null,
        modifier = modifier
            .size(size)
            .dropShadow(
                shape = RoundedCornerShape24Percent,
                shadow = Shadow(
                    radius = size * 0.2f,
                    color = Brown3C3014Alpha22,
                    offset = DpOffset(0.dp, maxOf(1.dp, size * 0.06f)),
                ),
            )
            .clip(RoundedCornerShape24Percent)
            .border(1.dp, GoldC09423Alpha25, RoundedCornerShape24Percent),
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

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppLogoLargeFontPreview() {
    AppPreviewBox { AppLogoSamples() }
}
