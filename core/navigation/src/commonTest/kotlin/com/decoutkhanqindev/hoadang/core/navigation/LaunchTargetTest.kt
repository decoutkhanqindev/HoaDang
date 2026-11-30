package com.decoutkhanqindev.hoadang.core.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LaunchTargetTest {
    @Test
    fun `every launch target of the entry table round trips through the intent extra`() {
        val targets = listOf(
            LaunchTarget(MainTabValue.TODAY, null),
            LaunchTarget(MainTabValue.CALENDAR, null),
            LaunchTarget(MainTabValue.MEMORIALS, AppDestination.MemorialDestination(7)),
            LaunchTarget(MainTabValue.FESTIVALS, AppDestination.FestivalDestination("tet")),
            LaunchTarget(MainTabValue.TODAY, AppDestination.PrayerDestination("van_khan_ram", "2026-12-23", source = "notification")),
            LaunchTarget(MainTabValue.PRACTICE, AppDestination.SutrasDestination),
            LaunchTarget(MainTabValue.PRACTICE, AppDestination.MindfulnessBellDestination),
        )

        targets.forEach { assertEquals(it, LaunchTarget.decode(it.encode())) }
    }

    @Test
    fun `a broken extra decodes to no target`() {
        assertNull(LaunchTarget.decode("not json"))
        assertNull(LaunchTarget.decode("""{"tab":"UNKNOWN","destination":null}"""))
        assertNull(LaunchTarget.decode("""{"tab":"TODAY","destination":{"type":"Missing"}}"""))
    }
}
