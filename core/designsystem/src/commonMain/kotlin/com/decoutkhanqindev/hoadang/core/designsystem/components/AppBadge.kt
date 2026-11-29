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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape10dp

@Composable
fun AppBadge(
    text: String,
    modifier: Modifier = Modifier,
    tint: AppGlassTint? = null,
) {
    val c = LocalAppColors.current
    val textColor = when (tint) {
        AppGlassTint.PRIMARY -> c.primaryDeep
        AppGlassTint.RED -> c.accentRedDeep
        null -> c.textBody
    }

    Box(
        modifier = modifier
            .heightIn(min = 30.dp)
            .appGlass(RoundedCornerShape10dp, tint = tint, blurRadius = 8.dp, hasShadow = false)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = textColor, maxLines = 1, style = BodySmallBold)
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

@Preview(widthDp = 360)
@Composable
private fun AppBadgeDarkPreview() {
    AppPreviewBox(isDark = true) { AppBadgeSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppBadgeLargeFontPreview() {
    AppPreviewBox { AppBadgeSamples() }
}
