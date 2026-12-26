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
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.unit.em
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineBox
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.scaleToFit
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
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
    val stripStyle = Number14.merge(letterSpacing = 0.08.em)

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
                .padding(horizontal = 12.dp)
                .wrapContentHeight(unbounded = true)
                .scaleToFit(isWidthFilled = true),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(text = weekday, color = { c.inkOnPrimary }, maxLines = 1, style = stripStyle)
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AppMiniLeafHole()
                AppMiniLeafHole()
            }
            BasicText(text = monthYear, color = { c.inkOnPrimary }, maxLines = 1, style = stripStyle)
        }
        Column(
            modifier = Modifier.padding(start = 12.dp, top = 7.dp, end = 12.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = solarDay,
                modifier = Modifier.lineBox(Number100.lineHeight),
                color = { c.primaryDeep },
                maxLines = 1,
                style = Number100,
            )
            BasicText(text = lunarDate, color = { c.accentRedDeep }, maxLines = 1, style = HeadlineLarge)
            BasicText(
                text = lunarYear,
                color = { c.textMuted },
                style = BodyLargeMedium.copy(textAlign = TextAlign.Center),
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
