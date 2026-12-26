package com.decoutkhanqindev.hoadang.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.PorterDuff
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.core.util.TypedValueCompat
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.decoutkhanqindev.hoadang.MainActivity
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRenderStyle
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView
import kotlin.reflect.KClass

data class WidgetPalette(
    val text: ColorProvider,
    val muted: ColorProvider,
    val primary: ColorProvider,
    val primaryMain: ColorProvider,
    val accent: ColorProvider,
    val line: ColorProvider,
    val tear: ColorProvider,
    @DrawableRes val watermark: Int,
) {
    companion object {
        const val TEXT_LIGHT = "light"
        const val TEXT_DARK = "dark"
        const val BACKGROUND_TRANSPARENT = "transparent"
        const val BACKGROUND_DARK = "dark"

        val PAPER = WidgetPalette(
            text = ColorProvider(R.color.widget_text_primary),
            muted = ColorProvider(R.color.widget_text_muted),
            primary = ColorProvider(R.color.widget_primary_deep),
            primaryMain = ColorProvider(R.color.widget_primary_main),
            accent = ColorProvider(R.color.widget_accent_red_deep),
            line = ColorProvider(R.color.widget_divider),
            tear = ColorProvider(R.color.widget_tear),
            watermark = R.drawable.widget_watermark,
        )

        val LIGHT = WidgetPalette(
            text = ColorProvider(R.color.widget_light_text),
            muted = ColorProvider(R.color.widget_light_muted),
            primary = ColorProvider(R.color.widget_light_primary),
            primaryMain = ColorProvider(R.color.widget_light_primary_main),
            accent = ColorProvider(R.color.widget_light_accent),
            line = ColorProvider(R.color.widget_light_line),
            tear = ColorProvider(R.color.widget_light_tear),
            watermark = R.drawable.widget_watermark_light,
        )
    }
}

fun WidgetRenderStyle.palette(): WidgetPalette = when (textColor) {
    WidgetPalette.TEXT_LIGHT -> WidgetPalette.LIGHT
    WidgetPalette.TEXT_DARK -> WidgetPalette.PAPER
    else -> when (background) {
        WidgetPalette.BACKGROUND_DARK, WidgetPalette.BACKGROUND_TRANSPARENT -> WidgetPalette.LIGHT
        else -> WidgetPalette.PAPER
    }
}

private val WidgetRenderStyle.hasFrame: Boolean
    get() = background != WidgetPalette.BACKGROUND_TRANSPARENT && background != WidgetPalette.BACKGROUND_DARK

fun WidgetRenderStyle.backgroundColor(context: Context): ColorProvider? {
    val alpha = (fillAlpha * 255).toInt()
    val tone = { color: Int -> Color(ColorUtils.setAlphaComponent(context.getColor(color), alpha)) }
    return when (background) {
        WidgetPalette.BACKGROUND_TRANSPARENT -> null
        WidgetRender.BACKGROUND_GLASS -> ColorProvider(tone(R.color.widget_glass))
        WidgetPalette.BACKGROUND_DARK -> ColorProvider(tone(R.color.widget_dark_background))
        else -> ColorProvider(tone(R.color.widget_paper))
    }
}

fun WidgetRenderStyle.backgroundArgb(context: Context): Int? {
    val alpha = (fillAlpha * 255).toInt()
    val tone = { color: Int -> ColorUtils.setAlphaComponent(context.getColor(color), alpha) }
    return when (background) {
        WidgetPalette.BACKGROUND_TRANSPARENT -> null
        WidgetRender.BACKGROUND_GLASS -> tone(R.color.widget_glass)
        WidgetPalette.BACKGROUND_DARK -> tone(R.color.widget_dark_background)
        else -> tone(R.color.widget_paper)
    }
}

fun launchModifier(context: Context, view: WidgetView?): GlanceModifier {
    val intent = Intent(context, MainActivity::class.java)
        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    view?.let {
        intent.putExtra(WidgetView.LAUNCH_EXTRA_KEY, it.launchTarget)
        intent.putExtra(WidgetView.TYPE_EXTRA_KEY, it.type)
    }
    return GlanceModifier.clickable(actionStartActivity(intent))
}

@Composable
fun WidgetSurface(
    context: Context,
    view: WidgetView?,
    watermarkAreaHeight: Float = 1f,
    content: @Composable () -> Unit,
) {
    val style = view?.render?.style
    val base = GlanceModifier
        .fillMaxSize()
        .cornerRadius(24.dp)
        .then(launchModifier(context, view))
    val modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        style?.backgroundColor(context)?.let { base.background(it) } ?: base
    } else {
        style?.backgroundArgb(context)?.let { argb ->
            val icon = Icon.createWithResource(context, R.drawable.widget_background)
                .setTint(argb)
                .setTintMode(PorterDuff.Mode.SRC_IN)
            base.background(ImageProvider(icon))
        } ?: base
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopStart,
    ) {
        val size = LocalSize.current
        val unit = minOf(size.width.value, size.height.value * watermarkAreaHeight)
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
            Image(
                provider = ImageProvider((style?.palette() ?: WidgetPalette.PAPER).watermark),
                contentDescription = null,
                modifier = GlanceModifier.size((unit * 0.67f).dp, (unit * 0.7f).dp),
                contentScale = ContentScale.FillBounds,
            )
        }
        if (view == null) {
            EmptyWidget()
        } else {
            content()
        }
        if (style?.hasFrame == true) {
            Image(
                provider = ImageProvider(R.drawable.widget_frame),
                contentDescription = null,
                modifier = GlanceModifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
        }
    }
}

@Composable
private fun EmptyWidget() {
    Column(modifier = GlanceModifier.fillMaxSize().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = androidx.glance.LocalContext.current.getString(R.string.widget_mo_app),
            style = TextStyle(color = ColorProvider(R.color.widget_text_primary), fontSize = 13.sp, textAlign = TextAlign.Center),
        )
    }
}

class WidgetText(private val context: Context, wantedScale: Float, maxScale: Float) {
    val scale: Float = (wantedScale * context.resources.configuration.fontScale).coerceAtMost(maxScale).coerceAtLeast(MIN_SCALE)

    fun style(
        color: ColorProvider,
        size: Float,
        isBold: Boolean = false,
        maxSize: Float = Float.MAX_VALUE,
    ): TextStyle = fixed(color, (size * scale).coerceAtMost(maxSize), isBold)

    fun fixed(color: ColorProvider, size: Float, isBold: Boolean = true): TextStyle = TextStyle(
        color = color,
        fontSize = context.dpToSp(size),
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
        fontFamily = FontFamily.Serif,
    )

    companion object {
        const val MIN_SCALE = 0.5f
        const val LINE_HEIGHT = 1.36f
        const val LETTER_WIDTH = 0.57f
        const val CAPITAL_WIDTH = 0.7f
    }
}

private fun Context.dpToSp(size: Float): TextUnit {
    val metrics = resources.displayMetrics
    return TypedValueCompat.pxToSp(TypedValueCompat.dpToPx(size, metrics), metrics).sp
}

fun errorViews(context: Context): RemoteViews = RemoteViews(context.packageName, R.layout.widget_error)

@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
suspend fun publishWidgetPreviews(context: Context): Boolean {
    val day = AndroidEntryPoints.widgetPreview(WidgetRender.TYPE_DAY_SMALL) ?: return false
    val receivers = mutableListOf<KClass<out GlanceAppWidgetReceiver>>(
        DaySmallWidgetReceiver::class,
        DayWideWidgetReceiver::class,
        MonthWidgetReceiver::class,
    )
    if (day.render.countdown != null) {
        receivers += CountdownWidgetReceiver::class
    } else {
        AppWidgetManager.getInstance(context).removeWidgetPreview(
            ComponentName(context, CountdownWidgetReceiver::class.java),
            AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN,
        )
    }
    val manager = GlanceAppWidgetManager(context)
    return receivers.map { manager.setWidgetPreviews(it) }
        .all { it == GlanceAppWidgetManager.SET_WIDGET_PREVIEWS_RESULT_SUCCESS }
}

abstract class TrackedWidgetReceiver(private val type: String) : GlanceAppWidgetReceiver() {
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        AndroidEntryPoints.trackWidget(AndroidEntryPoints.EVENT_WIDGET_ADDED, type)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        AndroidEntryPoints.trackWidget(AndroidEntryPoints.EVENT_WIDGET_REMOVED, type)
    }
}

