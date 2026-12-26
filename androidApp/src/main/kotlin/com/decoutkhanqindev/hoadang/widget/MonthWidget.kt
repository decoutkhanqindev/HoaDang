package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetCellRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView

class MonthWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(250.dp, 250.dp), DpSize(300.dp, 300.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = AndroidEntryPoints.widgetView(WidgetRender.TYPE_MONTH)
        provideContent {
            val view by AndroidEntryPoints.widgetViews(WidgetRender.TYPE_MONTH).collectAsState(initial)
            MonthFace(context = context, view = view)
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val view = AndroidEntryPoints.widgetPreview(WidgetRender.TYPE_MONTH)
        provideContent { MonthFace(context = context, view = view) }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, errorViews(context))
    }
}

@Composable
private fun MonthFace(context: Context, view: WidgetView?) {
    WidgetSurface(context = context, view = view) {
        val render = view?.render
        val month = render?.month ?: return@WidgetSurface
        val style = render.style
        val palette = style.palette()
        val size = LocalSize.current
        val weeks = month.cells.size / 7
        val title = context.getString(R.string.widget_month_title, month.month, month.year)
        val lunarLine = context.getString(R.string.widget_month_lunar, month.lunarMonths, month.yearCanChi)
        val text = WidgetText(
            context = context,
            wantedScale = style.textScale,
            maxScale = minOf(
                (size.height.value - 36f - weeks) / ((28f + 26f * weeks) * WidgetText.LINE_HEIGHT),
                (size.width.value - 20f) / 7f / (2f * 16f * WidgetText.LETTER_WIDTH + 4f),
            ),
        )
        val titleScale = (size.width.value - 40f) /
            (title.length * 16f * WidgetText.CAPITAL_WIDTH + lunarLine.length * 11f * WidgetText.LETTER_WIDTH)
        Column(modifier = GlanceModifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 12.dp)) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = title,
                    style = text.style(palette.primary, 16f, isBold = true, maxSize = 16f * titleScale),
                    maxLines = 1,
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = lunarLine,
                    style = text.style(palette.muted, 11f, maxSize = 11f * titleScale),
                    maxLines = 1,
                )
            }
            Row(modifier = GlanceModifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)) {
                context.getString(R.string.widget_weekdays).split(" ").forEachIndexed { index, label ->
                    Text(
                        text = label,
                        modifier = GlanceModifier.defaultWeight(),
                        style = text.style(if (index == 6) palette.accent else palette.muted, 12f, isBold = true)
                            .copy(textAlign = TextAlign.Center),
                        maxLines = 1,
                    )
                }
            }
            month.cells.chunked(7).forEach { week ->
                Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    Spacer(modifier = GlanceModifier.fillMaxWidth().height(1.dp).background(palette.line))
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                        week.forEachIndexed { index, cell ->
                            MonthCell(cell = cell, isSunday = index == 6, text = text, palette = palette)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.MonthCell(cell: WidgetCellRender, isSunday: Boolean, text: WidgetText, palette: WidgetPalette) {
    val base = GlanceModifier.defaultWeight().fillMaxHeight()
    val colors = if (cell.isToday) WidgetPalette.PAPER else palette
    val numberColor = when {
        cell.isToday -> colors.primary
        !cell.isInMonth -> colors.muted
        isSunday -> colors.accent
        else -> colors.text
    }
    Box(
        modifier = if (cell.isToday) base.background(ImageProvider(R.drawable.widget_today)) else base,
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = cell.solarDay, style = text.style(numberColor, 16f, isBold = true), maxLines = 1)
            if (cell.isInMonth && cell.isMoonDay) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(
                            if (cell.lunarDay.contains("/")) R.drawable.widget_moon_new else R.drawable.widget_moon_full,
                        ),
                        contentDescription = null,
                        modifier = GlanceModifier.size(5.dp),
                        colorFilter = ColorFilter.tint(colors.primaryMain),
                    )
                    Text(
                        text = cell.lunarDay,
                        modifier = GlanceModifier.padding(start = 2.dp),
                        style = text.style(colors.primaryMain, 10f, isBold = true),
                        maxLines = 1,
                    )
                }
            } else {
                Text(text = cell.lunarDay, style = text.style(colors.muted, 10f), maxLines = 1)
            }
        }
        if (cell.isInMonth && cell.hasAnniversary) {
            Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Image(
                    provider = ImageProvider(R.drawable.widget_petal),
                    contentDescription = null,
                    modifier = GlanceModifier.size(28.dp, 13.dp).padding(start = 22.dp, top = 5.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(colors.accent),
                )
            }
        }
    }
}

class MonthWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_MONTH) {
    override val glanceAppWidget: GlanceAppWidget = MonthWidget()
}
