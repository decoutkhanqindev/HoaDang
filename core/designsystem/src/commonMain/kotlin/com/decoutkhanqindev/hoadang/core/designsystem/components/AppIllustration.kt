package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppIllustration(
    image: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    tint: Color? = null,
) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppIllustrationPreview() {
    AppPreviewBox { AppIllustration(image = Res.drawable.ill_lotus, tint = LocalAppColors.current.lotusRed) }
}

@Preview(widthDp = 360)
@Composable
private fun AppIllustrationDarkPreview() {
    AppPreviewBox(isDark = true) { AppIllustration(image = Res.drawable.ill_lotus, tint = LocalAppColors.current.lotusRed) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppIllustrationLargeFontPreview() {
    AppPreviewBox { AppIllustration(image = Res.drawable.ill_lotus, tint = LocalAppColors.current.lotusRed) }
}
