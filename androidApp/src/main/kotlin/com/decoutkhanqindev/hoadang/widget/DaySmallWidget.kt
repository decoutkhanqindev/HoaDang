package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.unit.ColorProvider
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
                val size = LocalSize.current
                val unit = minOf(size.width, size.height).value
                val stripText = ColorProvider(R.color.widget_strip_text)
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(size.height * 0.2f)
                            .background(ImageProvider(R.drawable.widget_strip))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = day.weekday.uppercase(),
                            style = numberStyle(stripText, unit * 0.085f, style.textScale),
                            maxLines = 1,
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = context.getString(R.string.widget_month_year, day.month, day.year),
                            style = numberStyle(stripText, unit * 0.085f, style.textScale),
                            maxLines = 1,
                        )
                    }
                    Column(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = day.solarDay,
                            style = numberStyle(palette.primary, unit * 0.46f, 1f),
                            maxLines = 1,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = context.getString(R.string.widget_lunar_short, day.lunarDayMonth),
                                style = textStyle(palette.accent, unit * 0.09f, style.textScale, isBold = true),
                                maxLines = 1,
                            )
                            Text(
                                text = day.yearCanChi,
                                modifier = GlanceModifier.padding(start = 6.dp),
                                style = textStyle(palette.muted, unit * 0.085f, style.textScale),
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

class DaySmallWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_DAY_SMALL) {
    override val glanceAppWidget: GlanceAppWidget = DaySmallWidget()
}
