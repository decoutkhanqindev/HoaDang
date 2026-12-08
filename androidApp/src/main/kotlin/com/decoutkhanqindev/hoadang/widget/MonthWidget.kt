package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.unit.ColorProvider
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetCellRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRenderStyle

class MonthWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = AndroidEntryPoints.widgetView(WidgetRender.TYPE_MONTH)
        provideContent {
            val view by AndroidEntryPoints.widgetViews(WidgetRender.TYPE_MONTH).collectAsState(initial)
            WidgetSurface(context = context, view = view) {
                val render = view?.render
                val month = render?.month ?: return@WidgetSurface
                val style = render.style
                val palette = style.palette()
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = context.getString(R.string.widget_month_title, month.month, month.year),
                            style = textStyle(palette.primary, 13f, style.textScale, isBold = true),
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = context.getString(R.string.widget_month_lunar, month.lunarMonths, month.yearCanChi),
                            style = textStyle(palette.muted, 10f, style.textScale),
                        )
                    }
                    Row(modifier = GlanceModifier.fillMaxWidth().padding(top = 6.dp)) {
                        context.getString(R.string.widget_weekdays).split(" ").forEach { label ->
                            Text(
                                text = label,
                                modifier = GlanceModifier.defaultWeight(),
                                style = textStyle(palette.muted, 9f, style.textScale, isBold = true).copy(textAlign = TextAlign.Center),
                            )
                        }
                    }
                    month.cells.chunked(7).forEach { week ->
                        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                            week.forEach { cell -> MonthCell(cell = cell, style = style, palette = palette) }
                        }
                    }
                }
            }
        }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, errorViews(context))
    }
}

@Composable
private fun RowScope.MonthCell(cell: WidgetCellRender, style: WidgetRenderStyle, palette: WidgetPalette) {
    val base = GlanceModifier.defaultWeight().fillMaxHeight().cornerRadius(8.dp)
    Column(
        modifier = if (cell.isToday) base.background(ColorProvider(R.color.widget_primary_main)) else base,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val dayColor = when {
            cell.isToday -> ColorProvider(R.color.widget_light_text)
            cell.isInMonth -> palette.text
            else -> palette.muted
        }
        val lunarColor = when {
            cell.isToday -> ColorProvider(R.color.widget_light_text)
            cell.isInMonth && (cell.isMoonDay || cell.hasMark) -> palette.accent
            else -> palette.muted
        }
        Text(text = cell.solarDay, style = textStyle(dayColor, 12f, style.textScale, isBold = cell.isInMonth))
        Text(text = cell.lunarDay, style = textStyle(lunarColor, 8f, style.textScale, isBold = cell.isMoonDay))
    }
}

class MonthWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_MONTH) {
    override val glanceAppWidget: GlanceAppWidget = MonthWidget()
}
