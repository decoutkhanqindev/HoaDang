package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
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
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView

class DaySmallWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(110.dp, 110.dp), DpSize(156.dp, 156.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = AndroidEntryPoints.widgetView(WidgetRender.TYPE_DAY_SMALL)
        provideContent {
            val view by AndroidEntryPoints.widgetViews(WidgetRender.TYPE_DAY_SMALL).collectAsState(initial)
            DaySmallFace(context = context, view = view)
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val view = AndroidEntryPoints.widgetPreview(WidgetRender.TYPE_DAY_SMALL)
        provideContent { DaySmallFace(context = context, view = view) }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, errorViews(context))
    }
}

@Composable
private fun DaySmallFace(context: Context, view: WidgetView?) {
    WidgetSurface(context = context, view = view, watermarkAreaHeight = 0.8f) {
        val render = view?.render
        val day = render?.day ?: return@WidgetSurface
        val style = render.style
        val palette = style.palette()
        val size = LocalSize.current
        val unit = minOf(size.width, size.height).value
        val stripText = ColorProvider(R.color.widget_strip_text)
        val weekday = day.weekday.uppercase()
        val monthYear = context.getString(R.string.widget_month_year, day.month, day.year)
        val lunarDay = context.getString(R.string.widget_lunar_short, day.lunarDayMonth)
        val stripSize = (size.width.value - 32f) /
            (weekday.length * WidgetText.CAPITAL_WIDTH + monthYear.length * WidgetText.LETTER_WIDTH)
        val dateWidth = WidgetText.LETTER_WIDTH * unit * (lunarDay.length * 0.09f + day.yearCanChi.length * 0.085f)
        val text = WidgetText(context, style.textScale, maxScale = (size.width.value - 26f) / dateWidth)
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
                    text = weekday,
                    style = text.style(stripText, unit * 0.085f, maxSize = stripSize),
                    maxLines = 1,
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = monthYear,
                    style = text.style(stripText, unit * 0.085f, maxSize = stripSize),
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
                    style = text.fixed(palette.primary, unit * 0.46f),
                    maxLines = 1,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lunarDay,
                        style = text.style(palette.accent, unit * 0.09f, isBold = true),
                        maxLines = 1,
                    )
                    Text(
                        text = day.yearCanChi,
                        modifier = GlanceModifier.padding(start = 6.dp),
                        style = text.style(palette.muted, unit * 0.085f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

class DaySmallWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_DAY_SMALL) {
    override val glanceAppWidget: GlanceAppWidget = DaySmallWidget()
}
