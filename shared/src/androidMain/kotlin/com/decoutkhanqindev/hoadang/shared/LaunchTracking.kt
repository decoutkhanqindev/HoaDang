package com.decoutkhanqindev.hoadang.shared

import android.content.Intent
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView

internal fun Intent.launchEvents(): List<Pair<String, Map<String, Any?>>> {
    val intent = this
    val link = intent.getStringExtra(NotificationLink.EXTRA_KEY)?.let(NotificationLink::decode)
    val widgetType = intent.getStringExtra(WidgetView.TYPE_EXTRA_KEY)
    val target = intent.launchTarget()
    val tab = target?.tab?.name?.lowercase() ?: TAB_TODAY
    val source = when {
        link != null -> SOURCE_NOTIFICATION
        widgetType != null -> SOURCE_WIDGET
        else -> SOURCE_ICON
    }
    val destination = target?.destination?.let { it::class.simpleName } ?: tab
    return listOfNotNull(
        EVENT_APP_OPEN to mapOf(PARAM_SOURCE to source, PARAM_TAB to tab),
        link?.let { EVENT_NOTIFICATION_OPEN to it.trackingParams() },
        widgetType?.let { EVENT_WIDGET_TAP to mapOf(PARAM_TYPE to it, PARAM_TARGET to destination) },
    )
}

private fun NotificationLink.trackingParams(): Map<String, Any?> = when (this) {
    NotificationLink.Sutras -> mapOf(PARAM_TYPE to TYPE_MOON_DAY)
    NotificationLink.MindfulnessBell -> mapOf(PARAM_TYPE to TYPE_BELL)
    is NotificationLink.Target -> when (val target = target) {
        is NotificationTarget.Prayer -> mapOf(PARAM_TYPE to TYPE_MOON_DAY)
        is NotificationTarget.Festival -> mapOf(PARAM_TYPE to TYPE_OCCASION, PARAM_OCCASION_ID to target.occasionId)
        is NotificationTarget.Memorial -> mapOf(PARAM_TYPE to TYPE_ANNIVERSARY)
        is NotificationTarget.PersonalEvent -> mapOf(PARAM_TYPE to TYPE_EVENT)
    }
}

private const val EVENT_APP_OPEN = "app_open"
private const val EVENT_NOTIFICATION_OPEN = "notification_open"
private const val EVENT_WIDGET_TAP = "widget_tap"
private const val PARAM_SOURCE = "source"
private const val PARAM_TAB = "tab"
private const val PARAM_TYPE = "type"
private const val PARAM_TARGET = "target"
private const val PARAM_OCCASION_ID = "occasion_id"
private const val SOURCE_ICON = "icon"
private const val SOURCE_WIDGET = "widget"
private const val SOURCE_NOTIFICATION = "notification"
private const val TAB_TODAY = "today"
private const val TYPE_MOON_DAY = "ram_mung1"
private const val TYPE_OCCASION = "occasion"
private const val TYPE_ANNIVERSARY = "gio"
private const val TYPE_EVENT = "event"
private const val TYPE_BELL = "bell"
