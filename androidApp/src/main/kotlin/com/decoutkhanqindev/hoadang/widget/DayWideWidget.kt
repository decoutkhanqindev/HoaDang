package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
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
                Column(modifier = GlanceModifier.fillMaxWidth()) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Column(modifier = GlanceModifier.padding(end = 14.dp)) {
                            Text(text = day.weekday.uppercase(), style = textStyle(palette.primary, 12f, style.textScale, isBold = true))
                            Text(text = day.solarDay, style = textStyle(palette.primary, 54f, style.textScale, isBold = true))
                            Text(
                                text = context.getString(R.string.widget_month_and_year, day.month, day.year),
                                style = textStyle(palette.muted, 11f, style.textScale),
                            )
                        }
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(text = day.lunarDate, style = textStyle(palette.accent, 17f, style.textScale, isBold = true), maxLines = 1)
                            Text(
                                text = context.getString(R.string.widget_year_and_day, day.yearCanChi, day.dayCanChi),
                                style = textStyle(palette.muted, 11f, style.textScale),
                                maxLines = 2,
                            )
                            val quote = day.quote
                            if (style.isQuoteLine && quote != null) {
                                Text(
                                    text = quote,
                                    modifier = GlanceModifier.padding(top = 6.dp),
                                    style = textStyle(palette.text, 12f, style.textScale),
                                    maxLines = 3,
                                )
                            } else {
                                Text(
                                    text = context.getString(R.string.widget_gio_hoang_dao),
                                    modifier = GlanceModifier.padding(top = 6.dp),
                                    style = textStyle(palette.muted, 9f, style.textScale, isBold = true),
                                )
                                Text(
                                    text = day.goodHours.joinToString(" · "),
                                    style = textStyle(palette.primary, 12f, style.textScale, isBold = true),
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                    val event = day.eventLine
                    if (style.isEventLineVisible && event != null) {
                        Text(
                            text = event,
                            modifier = GlanceModifier.padding(top = 6.dp),
                            style = textStyle(palette.text, 11f, style.textScale),
                            maxLines = 1,
                        )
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
