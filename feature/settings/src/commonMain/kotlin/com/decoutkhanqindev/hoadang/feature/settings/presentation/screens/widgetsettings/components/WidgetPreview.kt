package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue163B78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlueC3D5F7
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Grey9CA8BB
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GreyEAF0F8
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ground0E1522
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ink161B26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RedA6211E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RedF7A49D
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape8dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Slate4E5768
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetPreviewColors
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextColorValue
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_chua_co_viec
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_countdown_date
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_gio_hoang_dao
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_lunar_short
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_and_year
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_lunar
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_title
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_year
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_ngay_nua
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_weekdays
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_year_and_day
import org.jetbrains.compose.resources.stringResource

@Composable
fun WidgetPreview(
    type: WidgetTypeValue,
    render: WidgetRender?,
    background: WidgetBackgroundValue,
    opacityPercent: Int,
    textColor: WidgetTextColorValue,
    isIos: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val colors = previewColors(textColor, background, isIos)
    val (width, height) = when (type) {
        WidgetTypeValue.DAY_WIDE -> 300 to 150
        WidgetTypeValue.MONTH -> 300 to 300
        WidgetTypeValue.DAY_SMALL, WidgetTypeValue.COUNTDOWN -> 156 to 156
    }
    val effectiveOpacity = if (isIos) 100 else opacityPercent

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape24dp)
            .background(Brush.verticalGradient(listOf(c.nightGlow, c.nightGround)))
            .clearAndSetSemantics {}
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(width.dp, height.dp).clip(RoundedCornerShape24dp)) {
            val fill = colors.background
            if (fill != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = effectiveOpacity / 100f }
                        .background(fill),
                )
            }
            if (render != null) {
                Box(modifier = Modifier.padding(14.dp)) {
                    when (type) {
                        WidgetTypeValue.DAY_SMALL -> DaySmallPreview(render, colors)
                        WidgetTypeValue.DAY_WIDE -> DayWidePreview(render, colors)
                        WidgetTypeValue.MONTH -> MonthPreview(render, colors)
                        WidgetTypeValue.COUNTDOWN -> CountdownPreview(render, colors)
                    }
                }
            }
        }
    }
}

@Composable
private fun previewColors(textColor: WidgetTextColorValue, background: WidgetBackgroundValue, isIos: Boolean): WidgetPreviewColors {
    val c = LocalAppColors.current
    val isDark = isSystemInDarkTheme()
    val fill = if (isIos) {
        if (isDark) Ground0E1522 else White
    } else {
        when (background) {
            WidgetBackgroundValue.TRANSPARENT -> null
            WidgetBackgroundValue.GLASS -> c.glassOpaque
            WidgetBackgroundValue.WHITE -> White
            WidgetBackgroundValue.DARK -> Ground0E1522
        }
    }
    val color = when {
        !isIos -> textColor
        isDark -> WidgetTextColorValue.LIGHT
        else -> WidgetTextColorValue.DARK
    }
    return when (color) {
        WidgetTextColorValue.LIGHT -> WidgetPreviewColors(GreyEAF0F8, Grey9CA8BB, BlueC3D5F7, RedF7A49D, fill)
        WidgetTextColorValue.DARK -> WidgetPreviewColors(Ink161B26, Slate4E5768, Blue163B78, RedA6211E, fill)
        WidgetTextColorValue.SYSTEM -> WidgetPreviewColors(c.textPrimary, c.textMuted, c.primaryDeep, c.accentRedDeep, fill)
    }
}

@Composable
private fun DaySmallPreview(render: WidgetRender, colors: WidgetPreviewColors) {
    val day = render.day ?: return
    val scale = render.style.textScale
    Column {
        Row(modifier = Modifier.width(128.dp)) {
            PreviewText(day.weekday.uppercase(), colors.primary, 11, scale, isBold = true, modifier = Modifier.weight(1f))
            PreviewText(stringResource(Res.string.widget_settings_month_year, day.month, day.year), colors.muted, 11, scale)
        }
        PreviewText(day.solarDay, colors.primary, 46, scale, isBold = true)
        PreviewText(stringResource(Res.string.widget_settings_lunar_short, day.lunarDayMonth), colors.accent, 14, scale, isBold = true)
        PreviewText(day.yearCanChi, colors.muted, 11, scale)
    }
}

@Composable
private fun DayWidePreview(render: WidgetRender, colors: WidgetPreviewColors) {
    val day = render.day ?: return
    val style = render.style
    val scale = style.textScale
    Column {
        Row {
            Column(modifier = Modifier.padding(end = 14.dp)) {
                PreviewText(day.weekday.uppercase(), colors.primary, 12, scale, isBold = true)
                PreviewText(day.solarDay, colors.primary, 54, scale, isBold = true)
                PreviewText(stringResource(Res.string.widget_settings_month_and_year, day.month, day.year), colors.muted, 11, scale)
            }
            Column(modifier = Modifier.weight(1f)) {
                PreviewText(day.lunarDate, colors.accent, 17, scale, isBold = true, maxLines = 1)
                PreviewText(stringResource(Res.string.widget_settings_year_and_day, day.yearCanChi, day.dayCanChi), colors.muted, 11, scale, maxLines = 2)
                val quote = day.quote
                if (style.isQuoteLine && quote != null) {
                    PreviewText(quote, colors.text, 12, scale, maxLines = 3, modifier = Modifier.padding(top = 6.dp))
                } else {
                    PreviewText(stringResource(Res.string.widget_settings_gio_hoang_dao), colors.muted, 9, scale, isBold = true, modifier = Modifier.padding(top = 6.dp))
                    PreviewText(day.goodHours.joinToString(" · "), colors.primary, 12, scale, isBold = true, maxLines = 2)
                }
            }
        }
        val event = day.eventLine
        if (style.isEventLineVisible && event != null) {
            PreviewText(event, colors.text, 11, scale, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun MonthPreview(render: WidgetRender, colors: WidgetPreviewColors) {
    val month = render.month ?: return
    val c = LocalAppColors.current
    val scale = render.style.textScale
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PreviewText(stringResource(Res.string.widget_settings_month_title, month.month, month.year), colors.primary, 13, scale, isBold = true, modifier = Modifier.weight(1f))
            PreviewText(stringResource(Res.string.widget_settings_month_lunar, month.lunarMonths, month.yearCanChi), colors.muted, 10, scale)
        }
        Row {
            stringResource(Res.string.widget_settings_weekdays).split(" ").forEach { label ->
                PreviewText(label, colors.muted, 9, scale, isBold = true, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        month.cells.chunked(7).forEach { week ->
            Row {
                week.forEach { cell ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape8dp)
                            .then(if (cell.isToday) Modifier.background(c.primaryMain) else Modifier),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val dayColor = when {
                            cell.isToday -> c.inkOnPrimary
                            cell.isInMonth -> colors.text
                            else -> colors.muted
                        }
                        val lunarColor = when {
                            cell.isToday -> c.inkOnPrimary
                            cell.isInMonth && (cell.isMoonDay || cell.hasMark) -> colors.accent
                            else -> colors.muted
                        }
                        PreviewText(cell.solarDay, dayColor, 12, scale, isBold = cell.isInMonth)
                        PreviewText(cell.lunarDay, lunarColor, 8, scale, isBold = cell.isMoonDay)
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownPreview(render: WidgetRender, colors: WidgetPreviewColors) {
    val scale = render.style.textScale
    val countdown = render.countdown
    if (countdown == null) {
        PreviewText(stringResource(Res.string.widget_settings_chua_co_viec), colors.muted, 13, scale)
        return
    }
    Column {
        PreviewText(countdown.title.uppercase(), colors.primary, 11, scale, isBold = true, maxLines = 2)
        Row(verticalAlignment = Alignment.Bottom) {
            PreviewText(countdown.daysLeft.toString(), colors.accent, 44, scale, isBold = true)
            PreviewText(stringResource(Res.string.widget_settings_ngay_nua), colors.accent, 12, scale, isBold = true, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        }
        val lunar = countdown.lunarDate
        PreviewText(if (lunar != null) stringResource(Res.string.widget_settings_countdown_date, lunar, countdown.solarDate) else countdown.solarDate, colors.muted, 10, scale, maxLines = 2)
    }
}

@Composable
private fun PreviewText(
    text: String,
    color: Color,
    size: Int,
    scale: Float,
    modifier: Modifier = Modifier,
    isBold: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign = TextAlign.Start,
) {
    BasicText(
        text = text,
        modifier = modifier,
        color = { color },
        maxLines = maxLines,
        style = LabelMediumBold.merge(TextStyle(fontSize = scaled(size, scale), fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium, textAlign = textAlign, lineHeight = scaled(size + 3, scale))),
    )
}

private fun scaled(size: Int, scale: Float): TextUnit = (size * scale).sp
