package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.shared.navigation.launchBackStack
import com.decoutkhanqindev.hoadang.shared.navigation.toLaunchTarget
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationLaunchTest {
    @Test
    fun `each notification opens the screen of the entry table`() {
        val cases = listOf(
            NotificationLink.Target(NotificationTarget.Prayer("van_khan_mung1", LocalDate(2026, 12, 9))) to LaunchTarget(
                MainTabValue.TODAY,
                AppDestination.PrayerDestination("van_khan_mung1", "2026-12-09", source = "notification"),
            ),
            NotificationLink.Target(NotificationTarget.Prayer(null, LocalDate(2026, 12, 9))) to
                LaunchTarget(MainTabValue.TODAY, null),
            NotificationLink.Sutras to LaunchTarget(MainTabValue.PRACTICE, AppDestination.SutrasDestination),
            NotificationLink.MindfulnessBell to
                LaunchTarget(MainTabValue.PRACTICE, AppDestination.MindfulnessBellDestination),
            NotificationLink.Target(NotificationTarget.Festival("tet")) to
                LaunchTarget(MainTabValue.FESTIVALS, AppDestination.FestivalDestination("tet")),
            NotificationLink.Target(NotificationTarget.Memorial(4)) to
                LaunchTarget(MainTabValue.MEMORIALS, AppDestination.MemorialDestination(4)),
            NotificationLink.Target(NotificationTarget.PersonalEvent(2)) to
                LaunchTarget(MainTabValue.MEMORIALS, AppDestination.EventFormDestination(eventId = 2)),
        )

        cases.forEach { (link, expected) -> assertEquals(expected, link.toLaunchTarget()) }
    }

    @Test
    fun `an anniversary notification opens the memorial above the memorials tab`() {
        val target = NotificationLink.Target(NotificationTarget.Memorial(4)).toLaunchTarget()

        assertEquals(
            listOf(AppDestination.MainDestination("MEMORIALS"), AppDestination.MemorialDestination(4)),
            launchBackStack(target),
        )
    }
}
