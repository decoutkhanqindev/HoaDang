package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550Alpha95
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade6E9468Alpha92
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number100
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha92

@Composable
fun AppMiniLeaf(
    weekday: String,
    monthYear: String,
    solarDay: String,
    lunarDate: String,
    lunarYear: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .widthIn(min = 220.dp)
            .width(IntrinsicSize.Max)
            .appGlass(RoundedCornerShape18dp)
            .clip(RoundedCornerShape18dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 30.dp)
                .drawWithCache {
                    val strip = Brush.verticalGradient(0f to Jade6E9468Alpha92, 1f to Jade4A7550Alpha95)
                    onDrawBehind { drawRect(strip) }
                }
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(text = weekday, color = { c.inkOnPrimary }, maxLines = 1, style = Number14)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AppMiniLeafHole()
                AppMiniLeafHole()
            }
            BasicText(text = monthYear, color = { c.inkOnPrimary }, maxLines = 1, style = Number14)
        }
        Column(
            modifier = Modifier.padding(start = 12.dp, top = 6.dp, end = 12.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(text = solarDay, color = { c.primaryDeep }, maxLines = 1, style = Number100)
            BasicText(text = lunarDate, color = { c.accentRedDeep }, maxLines = 1, style = DisplayMedium)
            BasicText(
                text = lunarYear,
                color = { c.textMuted },
                style = BodyXLargeMedium.copy(textAlign = TextAlign.Center),
            )
        }
    }
}

@Composable
private fun AppMiniLeafHole() {
    Spacer(
        modifier = Modifier
            .size(8.dp)
            .drawBehind { drawCircle(WhiteAlpha92) },
    )
}

@Composable
private fun AppMiniLeafSample() {
    AppMiniLeaf(
        weekday = "THỨ BA",
        monthYear = "12 · 2026",
        solarDay = "8",
        lunarDate = "30 tháng 10",
        lunarYear = "năm Bính Ngọ",
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppMiniLeafPreview() {
    AppPreviewBox { AppMiniLeafSample() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppMiniLeafLargeFontPreview() {
    AppPreviewBox { AppMiniLeafSample() }
}
