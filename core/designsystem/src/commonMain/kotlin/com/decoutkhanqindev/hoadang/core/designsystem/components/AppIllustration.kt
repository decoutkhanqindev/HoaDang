package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_blue
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_red
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppIllustration(
    image: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    alpha: Float = 1f,
) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = modifier.size(size),
        alpha = alpha,
    )
}

@Composable
private fun AppIllustrationSamples() {
    val alpha = LocalAppColors.current.lotusAlpha

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppIllustration(image = Res.drawable.ill_lotus_red, alpha = alpha)
        AppIllustration(image = Res.drawable.ill_lotus_blue, alpha = alpha)
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppIllustrationPreview() {
    AppPreviewBox { AppIllustrationSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppIllustrationDarkPreview() {
    AppPreviewBox(isDark = true) { AppIllustrationSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppIllustrationLargeFontPreview() {
    AppPreviewBox { AppIllustrationSamples() }
}
