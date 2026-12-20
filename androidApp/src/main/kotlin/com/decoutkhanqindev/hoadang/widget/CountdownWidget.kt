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
                val size = LocalSize.current
                val unit = minOf(size.width, size.height).value
                val countdown = render.countdown
                val innerWidth = size.width.value - 28f
                val numberSize = unit * if ((countdown?.daysLeft ?: 0) >= 100) 0.24f else 0.33f
                val textFor = { titleLines: Int ->
                    WidgetText(
                        context = context,
                        wantedScale = style.textScale,
                        maxScale = (size.height.value - 28f - numberSize * WidgetText.LINE_HEIGHT) /
                            ((titleLines * 12f + 25f) * WidgetText.LINE_HEIGHT),
                    )
                }
                val oneLineText = textFor(1)
                val titleWidth = (countdown?.title?.length ?: 0) * 12f * WidgetText.CAPITAL_WIDTH * oneLineText.scale
                val text = if (titleWidth > innerWidth - 18f) textFor(2) else oneLineText
                Column(
                    modifier = GlanceModifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (countdown == null) {
                        Text(
                            text = context.getString(R.string.widget_chua_co_viec),
                            style = text.style(palette.muted, 13f),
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
                            style = text.style(palette.muted, 12f, isBold = true),
                            maxLines = 2,
                        )
                    }
                    Row(modifier = GlanceModifier.padding(top = 2.dp), verticalAlignment = Alignment.Bottom) {
                        if (countdown.daysLeft == 0) {
                            val today = context.getString(R.string.widget_hom_nay)
                            Text(
                                text = today,
                                style = text.style(
                                    color = palette.accent,
                                    size = 26f,
                                    isBold = true,
                                    maxSize = innerWidth / (today.length * WidgetText.LETTER_WIDTH),
                                ),
                                maxLines = 1,
                            )
                        } else {
                            val days = countdown.daysLeft.toString()
                            val suffix = context.getString(R.string.widget_ngay_nua)
                            val suffixWidth = innerWidth - 8f - days.length * numberSize * WidgetText.LETTER_WIDTH
                            Text(
                                text = days,
                                style = text.fixed(palette.accent, numberSize),
                                maxLines = 1,
                            )
                            Text(
                                text = suffix,
                                modifier = GlanceModifier.padding(start = 6.dp, bottom = (numberSize * 0.17f).dp),
                                style = text.style(
                                    color = palette.accent,
                                    size = 14f,
                                    isBold = true,
                                    maxSize = suffixWidth / (suffix.length * WidgetText.LETTER_WIDTH),
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                    val lunar = countdown.lunarDate
                    Text(
                        text = if (lunar != null) context.getString(R.string.widget_countdown_date, lunar, countdown.solarDate) else countdown.solarDate,
                        style = text.style(palette.muted, 12.5f),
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
