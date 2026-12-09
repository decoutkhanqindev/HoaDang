package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.shared.navigation.toLaunchTarget
import kotlin.test.Test
import kotlin.test.assertEquals

class LaunchEventsTest {
    @Test
    fun `opening from the icon sends one app_open on today`() {
        assertEquals(
            listOf("app_open" to mapOf("source" to "icon", "tab" to "today")),
            launchEventsOf(link = null, widgetType = null, target = null),
        )
    }

    @Test
    fun `a festival notification sends app_open and notification_open with the occasion`() {
        val link = NotificationLink.Target(NotificationTarget.Festival("ong_tao"))

        assertEquals(
            listOf(
                "app_open" to mapOf("source" to "notification", "tab" to "festivals"),
                "notification_open" to mapOf("type" to "occasion", "occasion_id" to "ong_tao"),
            ),
            launchEventsOf(link, widgetType = null, target = link.toLaunchTarget()),
        )
    }

    @Test
    fun `each notification kind maps to its tracking type`() {
        val cases = listOf(
            NotificationLink.Sutras to "ram_mung1",
            NotificationLink.MindfulnessBell to "bell",
            NotificationLink.Target(NotificationTarget.Memorial(4)) to "gio",
            NotificationLink.Target(NotificationTarget.PersonalEvent(2)) to "event",
        )

        cases.forEach { (link, type) ->
            val notificationOpen = launchEventsOf(link, widgetType = null, target = link.toLaunchTarget()).last()
            assertEquals("notification_open" to mapOf<String, Any?>("type" to type), notificationOpen)
        }
    }

    @Test
    fun `a widget tap sends app_open and widget_tap with the opened screen`() {
        val target = LaunchTarget(MainTabValue.FESTIVALS, AppDestination.FestivalDestination("tet"))

        assertEquals(
            listOf(
                "app_open" to mapOf("source" to "widget", "tab" to "festivals"),
                "widget_tap" to mapOf("type" to "countdown", "target" to "FestivalDestination"),
            ),
            launchEventsOf(link = null, widgetType = "countdown", target = target),
        )
    }
}
