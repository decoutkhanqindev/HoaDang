package com.decoutkhanqindev.hoadang.widget

import android.content.Context
import android.content.Intent
import android.graphics.PorterDuff
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider as dayNightColor
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.decoutkhanqindev.hoadang.MainActivity
import com.decoutkhanqindev.hoadang.R
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRenderStyle
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView

data class WidgetPalette(
    val text: ColorProvider,
    val muted: ColorProvider,
    val primary: ColorProvider,
    val primaryMain: ColorProvider,
    val accent: ColorProvider,
    val line: ColorProvider,
    val tear: ColorProvider,
) {
    companion object {
        const val NUMBER_FONT = "sans-serif-condensed"
        const val TEXT_LIGHT = "light"
        const val TEXT_DARK = "dark"
        const val BACKGROUND_TRANSPARENT = "transparent"
        const val BACKGROUND_GLASS = "glass"
        const val BACKGROUND_DARK = "dark"
    }
}

fun WidgetRenderStyle.palette(): WidgetPalette = when (resolvedTextColor()) {
    WidgetPalette.TEXT_LIGHT -> WidgetPalette(
        text = ColorProvider(R.color.widget_light_text),
        muted = ColorProvider(R.color.widget_light_muted),
        primary = ColorProvider(R.color.widget_light_primary),
        primaryMain = ColorProvider(R.color.widget_light_primary_main),
        accent = ColorProvider(R.color.widget_light_accent),
        line = ColorProvider(R.color.widget_light_line),
        tear = ColorProvider(R.color.widget_light_tear),
    )
    WidgetPalette.TEXT_DARK -> WidgetPalette(
        text = ColorProvider(R.color.widget_dark_text),
        muted = ColorProvider(R.color.widget_dark_muted),
        primary = ColorProvider(R.color.widget_dark_primary),
        primaryMain = ColorProvider(R.color.widget_dark_primary_main),
        accent = ColorProvider(R.color.widget_dark_accent),
        line = ColorProvider(R.color.widget_dark_line),
        tear = ColorProvider(R.color.widget_dark_tear),
    )
    else -> WidgetPalette(
        text = ColorProvider(R.color.widget_text_primary),
        muted = ColorProvider(R.color.widget_text_muted),
        primary = ColorProvider(R.color.widget_primary_deep),
        primaryMain = ColorProvider(R.color.widget_primary_main),
        accent = ColorProvider(R.color.widget_accent_red_deep),
        line = ColorProvider(R.color.widget_divider),
        tear = ColorProvider(R.color.widget_tear),
    )
}

private fun WidgetRenderStyle.resolvedTextColor(): String? = when {
    textColor == WidgetPalette.TEXT_LIGHT || textColor == WidgetPalette.TEXT_DARK -> textColor
    background == WidgetPalette.BACKGROUND_GLASS -> null
    background == WidgetPalette.BACKGROUND_DARK || background == WidgetPalette.BACKGROUND_TRANSPARENT -> WidgetPalette.TEXT_LIGHT
    else -> WidgetPalette.TEXT_DARK
}

fun WidgetRenderStyle.backgroundColor(context: Context): ColorProvider? {
    val alpha = (opacity * 255).toInt()
    val tone = { color: Int -> Color(ColorUtils.setAlphaComponent(context.getColor(color), alpha)) }
    return when (background) {
        WidgetPalette.BACKGROUND_TRANSPARENT -> null
        WidgetPalette.BACKGROUND_GLASS -> dayNightColor(day = tone(R.color.widget_glass_day), night = tone(R.color.widget_glass_night))
        WidgetPalette.BACKGROUND_DARK -> ColorProvider(tone(R.color.widget_dark_background))
        else -> ColorProvider(tone(R.color.widget_white))
    }
}

fun WidgetRenderStyle.backgroundArgb(context: Context): Int? {
    val alpha = (opacity * 255).toInt()
    val tone = { color: Int -> ColorUtils.setAlphaComponent(context.getColor(color), alpha) }
    return when (background) {
        WidgetPalette.BACKGROUND_TRANSPARENT -> null
        WidgetPalette.BACKGROUND_GLASS ->
            tone(if (context.resources.configuration.isNightModeActive) R.color.widget_glass_night else R.color.widget_glass_day)
        WidgetPalette.BACKGROUND_DARK -> tone(R.color.widget_dark_background)
        else -> tone(R.color.widget_white)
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
        if (view == null) {
            EmptyWidget()
        } else {
            content()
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

fun textStyle(color: ColorProvider, size: Float, scale: Float, isBold: Boolean = false): TextStyle = TextStyle(
    color = color,
    fontSize = scaled(size, scale),
    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
)

fun numberStyle(color: ColorProvider, size: Float, scale: Float): TextStyle = TextStyle(
    color = color,
    fontSize = scaled(size, scale),
    fontWeight = FontWeight.Bold,
    fontFamily = FontFamily(WidgetPalette.NUMBER_FONT),
)

private fun scaled(size: Float, scale: Float): TextUnit = (size * scale).sp

fun errorViews(context: Context): RemoteViews = RemoteViews(context.packageName, R.layout.widget_error)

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

