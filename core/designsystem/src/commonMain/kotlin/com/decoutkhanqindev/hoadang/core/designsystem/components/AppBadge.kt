package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape10dp

@Composable
fun AppBadge(
    text: String,
    modifier: Modifier = Modifier,
    tint: AppGlassTint? = null,
    height: Dp = 30.dp,
) {
    val c = LocalAppColors.current
    val textColor = when (tint) {
        AppGlassTint.PRIMARY -> c.primaryDeep
        AppGlassTint.RED -> c.accentRedDeep
        null -> c.textBody
    }

    Box(
        modifier = modifier
            .heightIn(min = height)
            .appGlass(RoundedCornerShape10dp, tint = tint, blurRadius = 8.dp, hasShadow = false)
            .padding(horizontal = if (height < 30.dp) 10.dp else 12.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            style = if (height < 30.dp) LabelLargeBold else BodySmallBold,
        )
    }
}

@Composable
private fun AppBadgeSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppBadge(text = "Giỗ đầu", tint = AppGlassTint.RED)
        AppBadge(text = "Rằm", tint = AppGlassTint.PRIMARY)
        AppBadge(text = "Ngày nghỉ")
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppBadgePreview() {
    AppPreviewBox { AppBadgeSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppBadgeLargeFontPreview() {
    AppPreviewBox { AppBadgeSamples() }
}
