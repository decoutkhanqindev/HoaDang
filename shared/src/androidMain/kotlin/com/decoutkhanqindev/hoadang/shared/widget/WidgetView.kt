package com.decoutkhanqindev.hoadang.shared.widget

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.core.platform.widget.toWidgetRender
import com.decoutkhanqindev.hoadang.shared.navigation.toLaunchTarget

data class WidgetView(val type: String, val render: WidgetRender, val launchTarget: String) {
    companion object {
        const val LAUNCH_EXTRA_KEY = LaunchTarget.EXTRA_KEY
        const val TYPE_EXTRA_KEY = "widget_type"
    }
}

internal fun WidgetSnapshot.toWidgetView(type: String): WidgetView {
    val nextCountdown = countdown
    val launch = when {
        type == WidgetRender.TYPE_MONTH -> LaunchTarget(MainTabValue.CALENDAR, null)
        type == WidgetRender.TYPE_COUNTDOWN && nextCountdown != null -> NotificationLink.Target(nextCountdown.target).toLaunchTarget()
        else -> LaunchTarget(MainTabValue.TODAY, null)
    }
    return WidgetView(type = type, render = toWidgetRender(type), launchTarget = launch.encode())
}
