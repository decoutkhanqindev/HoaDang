package com.decoutkhanqindev.hoadang.shared

import android.content.Intent
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView

internal fun Intent.launchEvents(): List<Pair<String, Map<String, Any?>>> = launchEventsOf(
    link = getStringExtra(NotificationLink.EXTRA_KEY)?.let(NotificationLink::decode),
    widgetType = getStringExtra(WidgetView.TYPE_EXTRA_KEY),
    target = launchTarget(),
)
