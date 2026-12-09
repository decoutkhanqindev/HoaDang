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
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.Text
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender

class CountdownWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = AndroidEntryPoints.widgetView(WidgetRender.TYPE_COUNTDOWN)
        provideContent {
            val view by AndroidEntryPoints.widgetViews(WidgetRender.TYPE_COUNTDOWN).collectAsState(initial)
            WidgetSurface(context = context, view = view) {
                val render = view?.render
                val style = render?.style ?: return@WidgetSurface
                val palette = style.palette()
                val scale = style.textScale
                val size = LocalSize.current
                val unit = minOf(size.width, size.height).value
                val countdown = render.countdown
                Column(
                    modifier = GlanceModifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (countdown == null) {
                        Text(
                            text = context.getString(R.string.widget_chua_co_viec),
                            style = textStyle(palette.muted, 13f, scale),
                        )
                        return@Column
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            provider = ImageProvider(countdownIcon(countdown.kind)),
                            contentDescription = null,
                            modifier = GlanceModifier.size(14.dp),
                            colorFilter = ColorFilter.tint(palette.muted),
                        )
                        Text(
                            text = countdown.title.uppercase(),
                            modifier = GlanceModifier.padding(start = 4.dp),
                            style = textStyle(palette.muted, 12f, scale, isBold = true),
                            maxLines = 2,
                        )
                    }
                    val numberSize = unit * if (countdown.daysLeft >= 100) 0.26f else 0.33f
                    Row(modifier = GlanceModifier.padding(top = 2.dp), verticalAlignment = Alignment.Bottom) {
                        if (countdown.daysLeft == 0) {
                            Text(
                                text = context.getString(R.string.widget_hom_nay),
                                style = textStyle(palette.accent, 26f, scale, isBold = true),
                            )
                        } else {
                            Text(
                                text = countdown.daysLeft.toString(),
                                style = numberStyle(palette.accent, numberSize, 1f),
                                maxLines = 1,
                            )
                            Text(
                                text = context.getString(R.string.widget_ngay_nua),
                                modifier = GlanceModifier.padding(start = 6.dp, bottom = (numberSize * 0.17f).dp),
                                style = textStyle(palette.accent, 14f, scale, isBold = true),
                                maxLines = 1,
                            )
                        }
                    }
                    val lunar = countdown.lunarDate
                    Text(
                        text = if (lunar != null) context.getString(R.string.widget_countdown_date, lunar, countdown.solarDate) else countdown.solarDate,
                        style = textStyle(palette.muted, 12.5f, scale),
                        maxLines = 2,
                    )
                }
            }
        }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, errorViews(context))
    }
}

private fun countdownIcon(kind: String): Int = when (kind) {
    WidgetRender.COUNTDOWN_MEMORIAL -> R.drawable.ic_hd_portrait
    WidgetRender.COUNTDOWN_FESTIVAL -> R.drawable.ic_hd_festival
    WidgetRender.COUNTDOWN_MOON_NEW -> R.drawable.ic_hd_moon_new
    WidgetRender.COUNTDOWN_MOON_FULL -> R.drawable.ic_hd_moon_full
    else -> R.drawable.ic_hd_calendar
}

class CountdownWidgetReceiver : TrackedWidgetReceiver(WidgetRender.TYPE_COUNTDOWN) {
    override val glanceAppWidget: GlanceAppWidget = CountdownWidget()
}
