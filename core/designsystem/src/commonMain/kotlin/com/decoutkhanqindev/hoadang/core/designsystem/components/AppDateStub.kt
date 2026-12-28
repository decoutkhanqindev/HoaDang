package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineBox
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number44
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppDateStub(
    weekday: String,
    day: String,
    month: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: AppGlassTint = AppGlassTint.PRIMARY,
) {
    val c = LocalAppColors.current
    val toneColor = if (tone == AppGlassTint.RED) c.accentRed else c.primaryMain
    val weekdayColor = if (tone == AppGlassTint.RED) c.accentRedDeep else c.primaryMain
    val weekdayStyle = LabelMediumBold.copy(letterSpacing = 0.06.em)
    val description = "${weekday.lowercase()} $day ${month.lowercase()}, $title, $subtitle"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .appGlass(RoundedCornerShape16dp)
            .onClick(shape = RoundedCornerShape16dp, action = onClick)
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = description
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .width(70.dp)
                .padding(top = 8.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = weekday,
                modifier = Modifier.padding(horizontal = 5.dp),
                color = { weekdayColor },
                softWrap = false,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 4.sp, maxFontSize = weekdayStyle.fontSize),
                style = weekdayStyle,
            )
            Text(text = day, modifier = Modifier.lineBox(Number44.lineHeight), color = toneColor, style = Number44)
            BasicText(
                text = month,
                modifier = Modifier.padding(horizontal = 5.dp),
                color = { c.textBody },
                softWrap = false,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 4.sp, maxFontSize = LabelMediumSemiBold.fontSize),
                style = LabelMediumSemiBold,
            )
        }
        AppDateStubTear()
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, color = c.textPrimary, style = BodyLargeBold)
            Text(text = subtitle, color = c.textMuted, style = BodySmall)
        }
        Icon(
            painter = painterResource(Res.drawable.ic_caret_right),
            contentDescription = null,
            modifier = Modifier
                .padding(end = 10.dp)
                .size(20.dp),
            tint = c.textFaint,
        )
    }
}

@Composable
private fun AppDateStubTear() {
    val color = LocalAppColors.current.tearLine
    Spacer(
        modifier = Modifier
            .width(2.dp)
            .fillMaxHeight()
            .padding(vertical = 8.dp)
            .drawBehind {
                val dot = 2.dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = size.width,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dot, dot)),
                )
            },
    )
}

@Composable
private fun AppDateStubSamples() {
    AppDateStub(
        weekday = "THỨ TƯ",
        day = "23",
        month = "Tháng 12",
        title = "Giỗ ông nội",
        subtitle = "Còn 12 ngày",
        onClick = {},
        tone = AppGlassTint.RED,
    )
    AppDateStub(
        weekday = "CHỦ NHẬT",
        day = "15",
        month = "Rằm tháng 11",
        title = "Lễ rằm",
        subtitle = "Còn 3 ngày",
        onClick = {},
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppDateStubPreview() {
    AppPreviewBox { AppDateStubSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppDateStubLargeFontPreview() {
    AppPreviewBox { AppDateStubSamples() }
}
