package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo

@Composable
fun AppSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    startPadding: Dp = 4.dp,
) {
    val c = LocalAppColors.current
    Text(
        text = text.uppercase(),
        modifier = modifier
            .padding(start = startPadding, end = 4.dp, bottom = 8.dp)
            .semantics { heading() },
        color = c.goldText,
        style = Eyebrow.withHalo(),
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppSectionLabelPreview() {
    AppPreviewBox { AppSectionLabel(text = "Nhắc nhở") }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSectionLabelLargeFontPreview() {
    AppPreviewBox { AppSectionLabel(text = "Nhắc nhở") }
}
