package com.decoutkhanqindev.hoadang.shared.widget

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.shared.navigation.toLaunchTarget
import kotlinx.datetime.LocalDate

internal fun WidgetSnapshot.widgetLaunchTarget(type: String, date: LocalDate = today): LaunchTarget {
    val nextCountdown = countdown?.takeIf { date <= it.date }
    return when {
        type == WidgetRender.TYPE_MONTH -> LaunchTarget(MainTabValue.CALENDAR, null)
        type == WidgetRender.TYPE_COUNTDOWN && nextCountdown != null -> NotificationLink.Target(nextCountdown.target).toLaunchTarget()
        else -> LaunchTarget(MainTabValue.TODAY, null)
    }
}
