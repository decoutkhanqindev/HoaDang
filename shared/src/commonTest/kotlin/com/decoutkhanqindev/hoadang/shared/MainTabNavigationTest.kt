package com.decoutkhanqindev.hoadang.shared

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.shared.navigation.allowedFromOutside
import com.decoutkhanqindev.hoadang.shared.navigation.launchBackStack
import com.decoutkhanqindev.hoadang.shared.navigation.selectTab
import com.decoutkhanqindev.hoadang.shared.navigation.tabStackOf
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import kotlin.test.Test
import kotlin.test.assertEquals

class MainTabNavigationTest {
    private fun tabStack(vararg keys: NavKey) = NavBackStack<NavKey>().apply { keys.forEach(::add) }

    @Test
    fun `select tab keeps today at the root and at most one tab above it`() {
        val stack = tabStack(AppDestination.TodayDestination)

        stack.selectTab(MainTabValue.CALENDAR)
        assertEquals(listOf(AppDestination.TodayDestination, AppDestination.CalendarDestination), stack.toList())

        stack.selectTab(MainTabValue.MEMORIALS)
        assertEquals(listOf(AppDestination.TodayDestination, AppDestination.MemorialsDestination), stack.toList())

        stack.selectTab(MainTabValue.TODAY)
        assertEquals(listOf(AppDestination.TodayDestination), stack.toList())
    }

    @Test
    fun `selecting the open tab changes nothing`() {
        val stack = tabStack(AppDestination.TodayDestination, AppDestination.PracticeDestination)

        stack.selectTab(MainTabValue.PRACTICE)

        assertEquals(listOf(AppDestination.TodayDestination, AppDestination.PracticeDestination), stack.toList())
    }

    @Test
    fun `the first tab stack starts from today`() {
        assertEquals(listOf(AppDestination.TodayDestination), tabStackOf(MainTabValue.TODAY))
        assertEquals(
            listOf(AppDestination.TodayDestination, AppDestination.FestivalsDestination),
            tabStackOf(MainTabValue.FESTIVALS),
        )
    }

    @Test
    fun `each launch target of the entry table gives its back stack`() {
        val cases = listOf(
            null to listOf(AppDestination.MainDestination("TODAY")),
            LaunchTarget(MainTabValue.TODAY, null) to listOf(AppDestination.MainDestination("TODAY")),
            LaunchTarget(MainTabValue.CALENDAR, null) to listOf(AppDestination.MainDestination("CALENDAR")),
            LaunchTarget(MainTabValue.MEMORIALS, AppDestination.MemorialDestination(7)) to
                listOf(AppDestination.MainDestination("MEMORIALS"), AppDestination.MemorialDestination(7)),
            LaunchTarget(MainTabValue.FESTIVALS, AppDestination.FestivalDestination("tet")) to
                listOf(AppDestination.MainDestination("FESTIVALS"), AppDestination.FestivalDestination("tet")),
            LaunchTarget(MainTabValue.TODAY, AppDestination.PrayerDestination("van_khan_ram", "2026-12-23")) to
                listOf(AppDestination.MainDestination("TODAY"), AppDestination.PrayerDestination("van_khan_ram", "2026-12-23")),
            LaunchTarget(MainTabValue.PRACTICE, AppDestination.SutrasDestination) to
                listOf(AppDestination.MainDestination("PRACTICE"), AppDestination.SutrasDestination),
            LaunchTarget(MainTabValue.PRACTICE, AppDestination.MindfulnessBellDestination) to
                listOf(AppDestination.MainDestination("PRACTICE"), AppDestination.MindfulnessBellDestination),
        )

        cases.forEach { (target, expected) -> assertEquals(expected, launchBackStack(target)) }
    }

    @Test
    fun `a launch from outside keeps only the destinations of the entry table`() {
        val crop = LaunchTarget(MainTabValue.MEMORIALS, AppDestination.PortraitCropDestination("../databases/hoadang.db"))
        val backup = LaunchTarget(MainTabValue.TODAY, AppDestination.BackupDestination)
        val memorial = LaunchTarget(MainTabValue.MEMORIALS, AppDestination.MemorialDestination(4))

        assertEquals(LaunchTarget(MainTabValue.MEMORIALS, null), crop.allowedFromOutside())
        assertEquals(LaunchTarget(MainTabValue.TODAY, null), backup.allowedFromOutside())
        assertEquals(memorial, memorial.allowedFromOutside())
    }
}
