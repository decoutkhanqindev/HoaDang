package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.Text
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender

class DayWideWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = AndroidEntryPoints.widgetView(WidgetRender.TYPE_DAY_WIDE)
        provideContent {
            val view by AndroidEntryPoints.widgetViews(WidgetRender.TYPE_DAY_WIDE).collectAsState(initial)
            WidgetSurface(context = context, view = view) {
                val render = view?.render
                val day = render?.day ?: return@WidgetSurface
                val style = render.style
                val palette = style.palette()
                val quote = day.quote?.takeIf { style.isQuoteLine }
                val size = LocalSize.current
                val rightLines = if (quote != null) 100f else 92f
                val text = WidgetText(
                    context = context,
                    wantedScale = style.textScale,
                    maxScale = minOf(
                        (size.height.value - 12f) / (105f * WidgetText.LINE_HEIGHT),
                        (size.height.value - 18f) / (rightLines * WidgetText.LINE_HEIGHT),
                        (size.width.value - 30f) / 235f,
                    ),
                )
                Row(modifier = GlanceModifier.fillMaxSize()) {
                    Column(
                        modifier = GlanceModifier.width((104 * text.scale).dp).fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = day.weekday.uppercase(), style = text.style(palette.primaryMain, 14f), maxLines = 1)
                        Text(text = day.solarDay, style = text.style(palette.primary, 78f, isBold = true), maxLines = 1)
                        Text(
                            text = context.getString(R.string.widget_month_and_year, day.month, day.year),
                            style = text.style(palette.muted, 12.5f),
                            maxLines = 1,
                        )
                    }
                    Image(
                        provider = ImageProvider(R.drawable.widget_tear),
                        contentDescription = null,
                        modifier = GlanceModifier.width(2.dp).fillMaxHeight().padding(vertical = 14.dp),
                        contentScale = ContentScale.FillBounds,
                        colorFilter = ColorFilter.tint(palette.tear),
                    )
                    Column(
                        modifier = GlanceModifier.defaultWeight().fillMaxHeight().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = day.lunarDate, style = text.style(palette.accent, 21f, isBold = true), maxLines = 1)
                        Text(
                            text = context.getString(R.string.widget_year_and_day, day.yearCanChi, day.dayCanChi),
                            style = text.style(palette.muted, 12.5f),
                            maxLines = 2,
                        )
                        if (quote != null) {
                            Text(
                                text = quote,
                                modifier = GlanceModifier.padding(top = 8.dp),
                                style = text.style(palette.text, 14f),
                                maxLines = 3,
                            )
                        } else {
                            Row(modifier = GlanceModifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    provider = ImageProvider(R.drawable.ic_hd_hours),
                                    contentDescription = null,
                                    modifier = GlanceModifier.size(13.dp),
                                    colorFilter = ColorFilter.tint(palette.muted),
                                )
                                Text(
                                    text = context.getString(R.string.widget_gio_hoang_dao),
                                    modifier = GlanceModifier.padding(start = 4.dp),
                                    style = text.style(palette.muted, 11f),
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = day.goodHours.joinToString("  "),
                                modifier = GlanceModifier.padding(top = 2.dp),
                                style = text.style(palette.primary, 12f, isBold = true),
                                maxLines = 2,
                            )
                        }
                        val event = day.eventLine
                        if (style.isEventLineVisible && event != null) {
                            Text(
                                text = event,
                                modifier = GlanceModifier.padding(top = 6.dp),
                                style = text.style(palette.text, 11f, isBold = true),
                                maxLines = 1,
                            )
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

class DayWideWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_DAY_WIDE) {
    override val glanceAppWidget: GlanceAppWidget = DayWideWidget()
}
