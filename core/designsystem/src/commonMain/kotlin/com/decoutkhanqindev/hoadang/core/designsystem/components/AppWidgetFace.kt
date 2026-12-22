package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.appWallpaper
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineBox
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.scaleToFit
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_widget_watermark
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_hours
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_friday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_monday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_saturday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_sunday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_thursday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_tuesday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_wednesday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.widget_face_gio_hoang_dao
import com.decoutkhanqindev.hoadang.core.designsystem.resources.widget_face_ngay_nua
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CaptionMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550Alpha30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550Alpha95
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade6E9468Alpha92
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade2F5537Alpha08
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number12
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number16
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number60
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number72
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number80
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
@ReadOnlyComposable
fun appWidgetFaceColors(): AppWidgetFaceColors {
    val c = LocalAppColors.current
    return AppWidgetFaceColors(
        text = c.textPrimary,
        muted = c.textMuted,
        primary = c.primaryMain,
        primaryDeep = c.primaryDeep,
        accent = c.accentRedDeep,
        line = c.divider,
        tear = Jade4A7550Alpha30,
        watermark = Jade2F5537Alpha08,
    )
}

@Composable
fun AppWidgetDaySmall(
    weekday: String,
    monthYear: String,
    solarDay: String,
    lunarShort: String,
    yearCanChi: String,
    modifier: Modifier = Modifier,
    colors: AppWidgetFaceColors = appWidgetFaceColors(),
    textScale: Float = 1f,
) {
    val c = LocalAppColors.current
    val stripStyle = Number14.merge(letterSpacing = 0.08.em)
    val watermark = painterResource(Res.drawable.ill_widget_watermark)

    Column(modifier = modifier.clearAndSetSemantics {}) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.2f)
                .drawWithCache {
                    val strip = Brush.verticalGradient(listOf(Jade6E9468Alpha92, Jade4A7550Alpha95))
                    onDrawBehind { drawRect(strip) }
                }
                .padding(horizontal = 12.dp)
                .scaleToFit(isWidthFilled = true),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FaceText(text = weekday, color = c.inkOnPrimary, style = stripStyle, scale = textScale)
            FaceText(
                text = monthYear,
                color = c.inkOnPrimary,
                style = stripStyle,
                scale = textScale,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.8f)
                .watermark(watermark, colors.watermark)
                .scaleToFit(isWidthFixed = true),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FaceText(text = solarDay, color = colors.primaryDeep, style = Number72, scale = textScale)
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .scaleToFit(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FaceText(text = lunarShort, color = colors.accent, style = BodySmallBold, scale = textScale)
                FaceText(text = yearCanChi, color = colors.muted, style = LabelLargeMedium, scale = textScale)
            }
        }
    }
}

@Composable
fun AppWidgetDayWide(
    weekday: String,
    solarDay: String,
    monthAndYear: String,
    lunarDate: String,
    yearAndDay: String,
    goodHours: List<String>,
    modifier: Modifier = Modifier,
    quote: String? = null,
    eventLine: String? = null,
    colors: AppWidgetFaceColors = appWidgetFaceColors(),
    textScale: Float = 1f,
) {
    val watermark = painterResource(Res.drawable.ill_widget_watermark)

    Column(modifier = modifier.clearAndSetSemantics {}.watermark(watermark, colors.watermark)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .width(104.dp)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .scaleToFit(isWidthFixed = true),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FaceText(text = weekday, color = colors.primary, style = Number14.merge(letterSpacing = 0.08.em), scale = textScale)
                FaceText(text = solarDay, color = colors.primaryDeep, style = Number80, scale = textScale)
                FaceText(text = monthAndYear, color = colors.muted, style = LabelLargeSemiBold, scale = textScale)
            }
            Spacer(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .padding(vertical = 14.dp)
                    .drawBehind {
                        val dot = 2.dp.toPx()
                        drawLine(
                            color = colors.tear,
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = size.width,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dot, dot)),
                        )
                    },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .scaleToFit(isWidthFixed = true),
            ) {
                FaceText(text = lunarDate, color = colors.accent, style = HeadlineSmall, scale = textScale)
                FaceText(text = yearAndDay, color = colors.muted, style = LabelLargeMedium, scale = textScale)
                if (quote != null) {
                    FaceText(
                        text = quote,
                        color = colors.text,
                        style = ReadingSmall,
                        scale = textScale,
                        maxLines = 3,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Spacer(
                            modifier = Modifier
                                .size(13.dp)
                                .drawIcon(painterResource(Res.drawable.ic_hd_hours)) { colors.muted },
                        )
                        FaceText(
                            text = stringResource(Res.string.widget_face_gio_hoang_dao),
                            color = colors.muted,
                            style = LabelSmallSemiBold,
                            scale = textScale,
                        )
                    }
                    FlowRow(
                        modifier = Modifier.padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        goodHours.forEach { hour ->
                            FaceText(text = hour, color = colors.primaryDeep, style = LabelMediumBold, scale = textScale)
                        }
                    }
                }
                if (eventLine != null) {
                    FaceText(
                        text = eventLine,
                        color = colors.text,
                        style = LabelSmallSemiBold,
                        scale = textScale,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun AppWidgetCountdown(
    icon: DrawableResource,
    title: String,
    daysLeft: String,
    dateLine: String,
    modifier: Modifier = Modifier,
    colors: AppWidgetFaceColors = appWidgetFaceColors(),
    textScale: Float = 1f,
) {
    val watermark = painterResource(Res.drawable.ill_widget_watermark)

    Column(
        modifier = modifier
            .clearAndSetSemantics {}
            .watermark(watermark, colors.watermark)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .scaleToFit(isWidthFixed = true),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .size(14.dp)
                    .drawIcon(painterResource(icon)) { colors.muted },
            )
            FaceText(text = title, color = colors.muted, style = LabelMediumBold, scale = textScale, maxLines = 2)
        }
        Row(
            modifier = Modifier.scaleToFit(isStartAligned = true),
            verticalAlignment = Alignment.Bottom,
        ) {
            FaceText(text = daysLeft, color = colors.accent, style = Number60, scale = textScale)
            FaceText(
                text = stringResource(Res.string.widget_face_ngay_nua),
                color = colors.accent,
                style = BodySmallBold,
                scale = textScale,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            )
        }
        FaceText(text = dateLine, color = colors.muted, style = LabelLargeMedium, scale = textScale, maxLines = 2)
    }
}

@Composable
fun AppWidgetMonth(
    title: String,
    lunarLine: String,
    cells: List<AppMonthGridCell>,
    todayIndex: Int,
    modifier: Modifier = Modifier,
    colors: AppWidgetFaceColors = appWidgetFaceColors(),
    textScale: Float = 1f,
) {
    val watermark = painterResource(Res.drawable.ill_widget_watermark)
    val weekdays = listOf(
        stringResource(Res.string.weekday_short_monday),
        stringResource(Res.string.weekday_short_tuesday),
        stringResource(Res.string.weekday_short_wednesday),
        stringResource(Res.string.weekday_short_thursday),
        stringResource(Res.string.weekday_short_friday),
        stringResource(Res.string.weekday_short_saturday),
        stringResource(Res.string.weekday_short_sunday),
    )

    Column(
        modifier = modifier
            .clearAndSetSemantics {}
            .watermark(watermark, colors.watermark)
            .padding(horizontal = 10.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FaceText(text = title, color = colors.primaryDeep, style = Number16, scale = textScale)
            FaceText(
                text = lunarLine,
                color = colors.muted,
                style = LabelSmallSemiBold,
                scale = textScale,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
            weekdays.forEachIndexed { index, label ->
                FaceText(
                    text = label,
                    color = if (index == 6) colors.accent else colors.muted,
                    style = Number12,
                    scale = textScale,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        cells.chunked(7).forEachIndexed { row, week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .drawBehind { drawLine(colors.line, Offset.Zero, Offset(size.width, 0f), strokeWidth = 1.dp.toPx()) },
            ) {
                week.forEachIndexed { column, cell ->
                    MonthFaceCell(
                        cell = cell,
                        isToday = row * 7 + column == todayIndex,
                        faceColors = colors,
                        textScale = textScale,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthFaceCell(
    cell: AppMonthGridCell,
    isToday: Boolean,
    faceColors: AppWidgetFaceColors,
    textScale: Float,
    modifier: Modifier = Modifier,
) {
    val colors = if (isToday) appWidgetFaceColors() else faceColors
    val numberColor = when {
        isToday -> colors.primaryDeep
        !cell.isInMonth -> colors.muted
        cell.isSunday -> colors.accent
        else -> colors.text
    }
    val lunarColor = if (cell.isInMonth && cell.isSecondaryAccent) colors.primary else colors.muted

    Box(
        modifier = modifier.padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isToday) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .appGlassPick(RoundedCornerShape14dp, isTinted = true),
            )
        }
        Column(
            modifier = Modifier.scaleToFit(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FaceText(text = cell.primary, color = numberColor, style = Number16, scale = textScale)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (cell.isInMonth && (cell.isNewMoon || cell.isFullMoon)) {
                    AppMoonMark(size = 5.dp, color = colors.primary, isFull = cell.isFullMoon)
                }
                FaceText(text = cell.secondary, color = lunarColor, style = CaptionMedium, scale = textScale)
            }
        }
        if (cell.isInMonth && cell.hasAnniversary) {
            AppPetalMark(
                width = 6.dp,
                height = 8.dp,
                color = colors.accent,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = 11.dp, y = 3.dp),
            )
        }
    }
}

@Composable
private fun FaceText(
    text: String,
    color: Color,
    style: TextStyle,
    scale: Float,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start,
) {
    val scaled = style.scaled(scale)
    BasicText(
        text = text,
        modifier = if (maxLines == 1) modifier.lineBox(scaled.lineHeight) else modifier,
        color = { color },
        style = scaled.merge(TextStyle(textAlign = textAlign)),
        overflow = if (maxLines > 1) TextOverflow.Ellipsis else TextOverflow.Clip,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        autoSize = if (maxLines == 1) {
            TextAutoSize.StepBased(minFontSize = scaled.fontSize * 0.3f, maxFontSize = scaled.fontSize)
        } else {
            null
        },
    )
}

private fun TextStyle.scaled(scale: Float): TextStyle =
    if (scale == 1f) {
        this
    } else {
        copy(fontSize = fontSize * scale, lineHeight = if (lineHeight.isSpecified) lineHeight * scale else lineHeight)
    }

@Preview(widthDp = 360, heightDp = 600)
@Composable
private fun AppWidgetFacePreview() {
    Theme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appWallpaper()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppGlass(modifier = Modifier.size(width = 328.dp, height = 150.dp), shape = RoundedCornerShape24dp, isBlurred = false) {
                AppWidgetDayWide(
                    weekday = "THỨ BA",
                    solarDay = "8",
                    monthAndYear = "tháng 12, 2026",
                    lunarDate = "30 tháng 10",
                    yearAndDay = "năm Bính Ngọ · ngày Bính Thìn",
                    goodHours = listOf("Dần", "Thìn", "Tỵ", "Thân", "Dậu", "Hợi"),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AppGlass(modifier = Modifier.size(156.dp), shape = RoundedCornerShape24dp, isBlurred = false) {
                    AppWidgetDaySmall(
                        weekday = "THỨ BA",
                        monthYear = "12 · 2026",
                        solarDay = "8",
                        lunarShort = "30/10 âm",
                        yearCanChi = "Bính Ngọ",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                AppGlass(modifier = Modifier.size(156.dp), shape = RoundedCornerShape24dp, isBlurred = false) {
                    AppWidgetCountdown(
                        icon = Res.drawable.ic_hd_portrait,
                        title = "GIỖ BÀ NỘI",
                        daysLeft = "8",
                        dateLine = "8/11 âm · Thứ Tư 16/12",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            AppGlass(modifier = Modifier.size(width = 328.dp, height = 220.dp), shape = RoundedCornerShape24dp, isBlurred = false) {
                AppWidgetMonth(
                    title = "THÁNG 12 · 2026",
                    lunarLine = "10–11 âm · Bính Ngọ",
                    cells = previewMonthCells(),
                    todayIndex = 8,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

private fun previewMonthCells(): List<AppMonthGridCell> = (0 until 35).map { index ->
    val day = index - 0
    val solar = if (day < 1) 30 + day else if (day > 31) day - 31 else day
    val isInMonth = day in 1..31
    val lunar = (day + 22).let { if (it > 30) it - 30 else it }
    AppMonthGridCell(
        primary = solar.toString(),
        secondary = if (isInMonth && lunar == 1) "1/11" else lunar.toString(),
        isSecondaryAccent = isInMonth && (lunar == 1 || lunar == 15),
        isInMonth = isInMonth,
        isSunday = index % 7 == 6,
        isFullMoon = isInMonth && lunar == 15,
        isNewMoon = isInMonth && lunar == 1,
        hasOccasion = false,
        hasAnniversary = index == 16,
        isDayOff = false,
        contentDescription = "",
    )
}

@Preview(widthDp = 360, heightDp = 156)
@Composable
private fun AppWidgetDaySmallPickerPreview() {
    WidgetPickerFrame(width = 156.dp, height = 156.dp) {
        AppWidgetDaySmall(
            weekday = "THỨ BA",
            monthYear = "12 · 2026",
            solarDay = "8",
            lunarShort = "30/10 âm",
            yearCanChi = "Bính Ngọ",
            modifier = Modifier.fillMaxSize(),
            textScale = 1.15f,
        )
    }
}

@Preview(widthDp = 360, heightDp = 150)
@Composable
private fun AppWidgetDayWidePickerPreview() {
    WidgetPickerFrame(width = 300.dp, height = 150.dp) {
        AppWidgetDayWide(
            weekday = "THỨ BA",
            solarDay = "8",
            monthAndYear = "tháng 12, 2026",
            lunarDate = "30 tháng 10",
            yearAndDay = "năm Bính Ngọ · ngày Bính Thìn",
            goodHours = listOf("Dần", "Thìn", "Tỵ", "Thân", "Dậu", "Hợi"),
            modifier = Modifier.fillMaxSize(),
            textScale = 1.15f,
        )
    }
}

@Preview(widthDp = 360, heightDp = 156)
@Composable
private fun AppWidgetCountdownPickerPreview() {
    WidgetPickerFrame(width = 156.dp, height = 156.dp) {
        AppWidgetCountdown(
            icon = Res.drawable.ic_hd_portrait,
            title = "GIỖ BÀ NỘI",
            daysLeft = "8",
            dateLine = "8/11 âm · Thứ Tư 16/12",
            modifier = Modifier.fillMaxSize(),
            textScale = 1.15f,
        )
    }
}

@Preview(widthDp = 360, heightDp = 300)
@Composable
private fun AppWidgetMonthPickerPreview() {
    WidgetPickerFrame(width = 300.dp, height = 300.dp) {
        AppWidgetMonth(
            title = "THÁNG 12 · 2026",
            lunarLine = "10–11 âm · Bính Ngọ",
            cells = previewMonthCells(),
            todayIndex = 8,
            modifier = Modifier.fillMaxSize(),
            textScale = 1.15f,
        )
    }
}

@Composable
private fun WidgetPickerFrame(width: Dp, height: Dp, content: @Composable () -> Unit) {
    Theme {
        val c = LocalAppColors.current
        Box(
            modifier = Modifier
                .wrapContentSize(Alignment.TopStart)
                .size(width, height)
                .clip(RoundedCornerShape24dp)
                .drawBehind { drawRect(c.glassOpaque, alpha = 0.9f) }
                .border(1.dp, c.glassBorder, RoundedCornerShape24dp),
        ) {
            content()
        }
    }
}

private fun Modifier.watermark(painter: Painter, color: Color): Modifier = drawWithCache {
    val unit = minOf(size.width, size.height)
    val markSize = Size(unit * 0.67f, unit * 0.7f)
    val filter = ColorFilter.tint(color)
    onDrawBehind {
        translate(size.width - markSize.width, size.height - markSize.height) {
            with(painter) { draw(markSize, colorFilter = filter) }
        }
    }
}
