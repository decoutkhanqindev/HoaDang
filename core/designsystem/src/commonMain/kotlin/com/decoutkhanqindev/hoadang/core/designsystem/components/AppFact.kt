package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors

@Composable
fun AppFact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueStyle: TextStyle = BodyLargeBold,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .bottomDivider()
            .padding(vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        BasicText(text = label, color = { c.goldText }, style = Eyebrow)
        BasicText(text = value, color = { c.textPrimary }, style = valueStyle)
    }
}

@Composable
private fun AppFactSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppFact(label = "NGÀY", value = "Bính Thìn", modifier = Modifier.weight(1f))
        AppFact(label = "TIẾT KHÍ", value = "Đại tuyết", modifier = Modifier.weight(1f))
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppFactPreview() {
    AppPreviewBox { AppFactSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppFactLargeFontPreview() {
    AppPreviewBox { AppFactSamples() }
}
