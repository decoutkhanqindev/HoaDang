package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGridCell
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetCountdown
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetDaySmall
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetDayWide
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetFaceColors
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetMonth
import com.decoutkhanqindev.hoadang.core.designsystem.components.appWidgetFaceColors
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_full
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_new
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ground0E1522
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Lacquer2E1E18
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Lacquer5A2E22
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Lacquer84422E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Lacquer9A6630
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha10
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha50
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha78
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextColorValue
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_chua_co_viec
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_countdown_date
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_lunar_short
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_and_year
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_lunar
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_title
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_month_year
import com.decoutkhanqindev.hoadang.feature.settings.resources.widget_settings_year_and_day
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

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
    val colors = previewColors(textColor, background, isIos)
    val fill = previewFill(background, isIos)
    val (width, height) = when (type) {
        WidgetTypeValue.DAY_WIDE -> 300 to 150
        WidgetTypeValue.MONTH -> 300 to 300
        WidgetTypeValue.DAY_SMALL, WidgetTypeValue.COUNTDOWN -> 156 to 156
    }
    val fillAlpha = if (isIos) 1f else WidgetRender.fillAlpha(background.key, opacityPercent / 100f)
    val hasFrame = fill != null && (isIos || background != WidgetBackgroundValue.DARK)
    val frameColor = LocalAppColors.current.glassBorder

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape24dp)
            .lacquerWallpaper()
            .border(1.dp, WhiteAlpha50, RoundedCornerShape24dp)
            .clearAndSetSemantics {}
            .padding(vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width.dp, height.dp)
                .clip(RoundedCornerShape24dp)
                .then(if (hasFrame) Modifier.border(1.dp, frameColor, RoundedCornerShape24dp) else Modifier),
        ) {
            if (fill != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = fillAlpha }
                        .background(fill),
                )
            }
            if (render != null) {
                when (type) {
                    WidgetTypeValue.DAY_SMALL -> DaySmallFace(render, colors)
                    WidgetTypeValue.DAY_WIDE -> DayWideFace(render, colors)
                    WidgetTypeValue.MONTH -> MonthFace(render, colors)
                    WidgetTypeValue.COUNTDOWN -> CountdownFace(render, colors)
                }
            }
        }
    }
}

@Composable
private fun previewColors(
    textColor: WidgetTextColorValue,
    background: WidgetBackgroundValue,
    isIos: Boolean,
): AppWidgetFaceColors {
    val isLight = !isIos && when {
        textColor != WidgetTextColorValue.SYSTEM -> textColor == WidgetTextColorValue.LIGHT
        else -> background == WidgetBackgroundValue.DARK || background == WidgetBackgroundValue.TRANSPARENT
    }
    return if (isLight) {
        AppWidgetFaceColors(White, WhiteAlpha78, White, White, White, line = WhiteAlpha10, tear = WhiteAlpha50, watermark = WhiteAlpha10)
    } else {
        appWidgetFaceColors()
    }
}

@Composable
private fun previewFill(background: WidgetBackgroundValue, isIos: Boolean): Color? {
    val c = LocalAppColors.current
    return if (isIos) {
        c.surfaceGlass
    } else {
        when (background) {
            WidgetBackgroundValue.TRANSPARENT -> null
            WidgetBackgroundValue.GLASS -> c.glassOpaque
            WidgetBackgroundValue.WHITE -> c.surfaceGlass
            WidgetBackgroundValue.DARK -> Ground0E1522
        }
    }
}

@Composable
private fun DaySmallFace(render: WidgetRender, colors: AppWidgetFaceColors) {
    val day = render.day ?: return
    AppWidgetDaySmall(
        weekday = day.weekday.uppercase(),
        monthYear = stringResource(Res.string.widget_settings_month_year, day.month, day.year),
        solarDay = day.solarDay,
        lunarShort = stringResource(Res.string.widget_settings_lunar_short, day.lunarDayMonth),
        yearCanChi = day.yearCanChi,
        modifier = Modifier.fillMaxSize(),
        colors = colors,
        textScale = render.style.textScale,
    )
}

@Composable
private fun DayWideFace(render: WidgetRender, colors: AppWidgetFaceColors) {
    val day = render.day ?: return
    val style = render.style
    AppWidgetDayWide(
        weekday = day.weekday.uppercase(),
        solarDay = day.solarDay,
        monthAndYear = stringResource(Res.string.widget_settings_month_and_year, day.month, day.year),
        lunarDate = day.lunarDate,
        yearAndDay = stringResource(Res.string.widget_settings_year_and_day, day.yearCanChi, day.dayCanChi),
        goodHours = day.goodHours,
        modifier = Modifier.fillMaxSize(),
        quote = day.quote?.takeIf { style.isQuoteLine },
        eventLine = day.eventLine?.takeIf { style.isEventLineVisible },
        colors = colors,
        textScale = style.textScale,
    )
}

@Composable
private fun MonthFace(render: WidgetRender, colors: AppWidgetFaceColors) {
    val month = render.month ?: return
    AppWidgetMonth(
        title = stringResource(Res.string.widget_settings_month_title, month.month, month.year),
        lunarLine = stringResource(Res.string.widget_settings_month_lunar, month.lunarMonths, month.yearCanChi),
        cells = month.cells.mapIndexed { index, cell ->
            val isNewMoon = cell.isMoonDay && cell.lunarDay.contains("/")
            AppMonthGridCell(
                primary = cell.solarDay,
                secondary = cell.lunarDay,
                isSecondaryAccent = cell.isMoonDay,
                isInMonth = cell.isInMonth,
                isSunday = index % 7 == 6,
                isFullMoon = cell.isMoonDay && !isNewMoon,
                isNewMoon = isNewMoon,
                hasOccasion = false,
                hasAnniversary = cell.hasAnniversary,
                isDayOff = false,
                contentDescription = "",
            )
        },
        todayIndex = month.cells.indexOfFirst { it.isToday },
        modifier = Modifier.fillMaxSize(),
        colors = colors,
        textScale = render.style.textScale,
    )
}

@Composable
private fun CountdownFace(render: WidgetRender, colors: AppWidgetFaceColors) {
    val countdown = render.countdown
    if (countdown == null) {
        Box(modifier = Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
            BasicText(
                text = stringResource(Res.string.widget_settings_chua_co_viec),
                color = { colors.muted },
                style = BodySmallMedium,
            )
        }
        return
    }
    val lunarDate = countdown.lunarDate
    AppWidgetCountdown(
        icon = countdownIcon(countdown.kind),
        title = countdown.title.uppercase(),
        daysLeft = countdown.daysLeft.toString(),
        dateLine = if (lunarDate != null) {
            stringResource(Res.string.widget_settings_countdown_date, lunarDate, countdown.solarDate)
        } else {
            countdown.solarDate
        },
        modifier = Modifier.fillMaxSize(),
        colors = colors,
        textScale = render.style.textScale,
    )
}

private fun countdownIcon(kind: String): DrawableResource = when (kind) {
    WidgetRender.COUNTDOWN_MEMORIAL -> DesignRes.drawable.ic_hd_portrait
    WidgetRender.COUNTDOWN_FESTIVAL -> DesignRes.drawable.ic_hd_festival
    WidgetRender.COUNTDOWN_MOON_NEW -> DesignRes.drawable.ic_hd_moon_new
    WidgetRender.COUNTDOWN_MOON_FULL -> DesignRes.drawable.ic_hd_moon_full
    else -> DesignRes.drawable.ic_hd_calendar
}

private fun Modifier.lacquerWallpaper(): Modifier = drawWithCache {
    val wall = Brush.linearGradient(
        0f to Lacquer2E1E18,
        0.38f to Lacquer5A2E22,
        0.7f to Lacquer84422E,
        1f to Lacquer9A6630,
        start = Offset(size.width * 0.19f, -size.height * 0.02f),
        end = Offset(size.width * 0.81f, size.height * 1.02f),
    )
    onDrawBehind { drawRect(wall) }
}
