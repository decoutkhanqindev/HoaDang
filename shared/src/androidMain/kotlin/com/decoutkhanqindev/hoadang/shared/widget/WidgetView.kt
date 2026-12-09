package com.decoutkhanqindev.hoadang.shared.widget

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.core.platform.widget.toWidgetRender

data class WidgetView(val type: String, val render: WidgetRender, val launchTarget: String) {
    companion object {
        const val LAUNCH_EXTRA_KEY = LaunchTarget.EXTRA_KEY
        const val TYPE_EXTRA_KEY = "widget_type"
    }
}

internal fun WidgetSnapshot.toWidgetView(type: String): WidgetView =
    WidgetView(type = type, render = toWidgetRender(type), launchTarget = widgetLaunchTarget(type).encode())
