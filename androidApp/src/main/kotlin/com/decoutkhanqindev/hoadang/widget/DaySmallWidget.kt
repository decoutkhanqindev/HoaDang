package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.text.Text
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender

class DaySmallWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = AndroidEntryPoints.widgetView(WidgetRender.TYPE_DAY_SMALL)
        provideContent {
            val view by AndroidEntryPoints.widgetViews(WidgetRender.TYPE_DAY_SMALL).collectAsState(initial)
            WidgetSurface(context = context, view = view) {
                val render = view?.render
                val day = render?.day ?: return@WidgetSurface
                val style = render.style
                val palette = style.palette()
                Column(modifier = GlanceModifier.fillMaxWidth()) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Text(text = day.weekday.uppercase(), style = textStyle(palette.primary, 11f, style.textScale, isBold = true))
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = context.getString(R.string.widget_month_year, day.month, day.year),
                            style = textStyle(palette.muted, 11f, style.textScale),
                        )
                    }
                    Text(text = day.solarDay, style = textStyle(palette.primary, 46f, style.textScale, isBold = true))
                    Text(
                        text = context.getString(R.string.widget_lunar_short, day.lunarDayMonth),
                        style = textStyle(palette.accent, 14f, style.textScale, isBold = true),
                    )
                    Text(text = day.yearCanChi, style = textStyle(palette.muted, 11f, style.textScale))
                }
            }
        }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, errorViews(context))
    }
}

class DaySmallWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_DAY_SMALL) {
    override val glanceAppWidget: GlanceAppWidget = DaySmallWidget()
}
