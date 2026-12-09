package com.decoutkhanqindev.hoadang.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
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
    val accent: ColorProvider,
) {
    companion object {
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
        accent = ColorProvider(R.color.widget_light_accent),
    )
    WidgetPalette.TEXT_DARK -> WidgetPalette(
        text = ColorProvider(R.color.widget_dark_text),
        muted = ColorProvider(R.color.widget_dark_muted),
        primary = ColorProvider(R.color.widget_dark_primary),
        accent = ColorProvider(R.color.widget_dark_accent),
    )
    else -> WidgetPalette(
        text = ColorProvider(R.color.widget_text_primary),
        muted = ColorProvider(R.color.widget_text_muted),
        primary = ColorProvider(R.color.widget_primary_deep),
        accent = ColorProvider(R.color.widget_accent_red_deep),
    )
}

private fun WidgetRenderStyle.resolvedTextColor(): String? = when {
    textColor == WidgetPalette.TEXT_LIGHT || textColor == WidgetPalette.TEXT_DARK -> textColor
    background == WidgetPalette.BACKGROUND_GLASS -> null
    background == WidgetPalette.BACKGROUND_DARK || background == WidgetPalette.BACKGROUND_TRANSPARENT -> WidgetPalette.TEXT_LIGHT
    else -> WidgetPalette.TEXT_DARK
}

fun WidgetRenderStyle.backgroundColor(context: Context): Color? {
    val base = when (background) {
        WidgetPalette.BACKGROUND_TRANSPARENT -> return null
        WidgetPalette.BACKGROUND_GLASS -> R.color.widget_glass
        WidgetPalette.BACKGROUND_DARK -> R.color.widget_dark_background
        else -> R.color.widget_white
    }
    return Color(ColorUtils.setAlphaComponent(context.getColor(base), (opacity * 255).toInt()))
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
    val background = view?.render?.style?.backgroundColor(context)
    val base = GlanceModifier
        .fillMaxSize()
        .cornerRadius(24.dp)
        .then(launchModifier(context, view))
    Box(
        modifier = (if (background != null) base.background(background) else base).padding(14.dp),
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
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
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

