package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.CanChi
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.MonthCell
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.URLByAppendingPathComponent
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.NSUUID
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalForeignApi::class)
class IosWidgetManagerTest {
    @Test
    fun `buildWidgetJson creates correct structure with version 1`() {
        val snapshot = testSnapshot()
        val json = buildWidgetJson(snapshot) { _, _, _ -> "today" }

        assertEquals(1, json["version"])
    }

    @Test
    fun `buildWidgetJson has entries equal to widgetDates size`() {
        val snapshot = testSnapshot()
        val json = buildWidgetJson(snapshot) { _, _, _ -> "today" }
        val entries = json["entries"] as? List<*> ?: emptyList<Any?>()

        assertEquals(snapshot.widgetDates().size, entries.size)
    }

    @Test
    fun `buildWidgetJson entry has all required keys`() {
        val snapshot = testSnapshot()
        val json = buildWidgetJson(snapshot) { _, _, _ -> "today" }
        val entries = json["entries"] as? List<*> ?: emptyList<Any?>()
        val firstEntry = entries.firstOrNull() as? Map<*, *> ?: emptyMap<Any?, Any?>()

        assertTrue(firstEntry.containsKey("date"))
        assertTrue(firstEntry.containsKey("day"))
        assertTrue(firstEntry.containsKey("styles"))
        assertTrue(firstEntry.containsKey("launches"))
    }

    @Test
    fun `buildWidgetJson does not include null values`() {
        val snapshot = testSnapshotWithoutQuote()
        val json = buildWidgetJson(snapshot) { _, _, _ -> "today" }
        val entries = json["entries"] as? List<*> ?: emptyList<Any?>()
        val firstEntry = entries.firstOrNull() as? Map<*, *> ?: emptyMap<Any?, Any?>()
        val day = firstEntry["day"] as? Map<*, *> ?: emptyMap<Any?, Any?>()

        assertFalse(day.containsKey("quote"))
    }

    @Test
    fun `buildWidgetJson styles contains all four types`() {
        val snapshot = testSnapshot()
        val json = buildWidgetJson(snapshot) { _, _, _ -> "today" }
        val entries = json["entries"] as? List<*> ?: emptyList<Any?>()
        val firstEntry = entries.firstOrNull() as? Map<*, *> ?: emptyMap<Any?, Any?>()
        val styles = firstEntry["styles"] as? Map<*, *> ?: emptyMap<Any?, Any?>()

        assertTrue(styles.containsKey(WidgetRender.TYPE_DAY_SMALL))
        assertTrue(styles.containsKey(WidgetRender.TYPE_DAY_WIDE))
        assertTrue(styles.containsKey(WidgetRender.TYPE_MONTH))
        assertTrue(styles.containsKey(WidgetRender.TYPE_COUNTDOWN))
    }

    @Test
    fun `writeSnapshot writes json the widget can decode then reloads timelines`() = runTest {
        var reloadCount = 0
        val url = NSURL.fileURLWithPath(NSTemporaryDirectory()).URLByAppendingPathComponent("widgets-${NSUUID().UUIDString}.json")
        val manager = IosWidgetManager(
            buildSnapshot = { Result.success(testSnapshot()) },
            launchTargetOf = { _, _, _ -> "today" },
            reloadAll = { reloadCount++ },
            currentKinds = { emptySet() },
            fileUrl = { url },
        )

        manager.writeSnapshot(testSnapshot())

        val text = NSString.stringWithContentsOfFile(url?.path.orEmpty(), NSUTF8StringEncoding, null).orEmpty()
        assertTrue(text.startsWith("{"), text)
        assertTrue(text.contains("\"version\":1"))
        assertTrue(text.contains("\"isInMonth\":1"), text.substringAfter("cells").take(250))
        assertTrue(text.contains("\"isQuoteLine\":0"), text.takeLast(400))
        assertTrue(text.contains("\"hasAnniversary\":0"), text.substringAfter("cells").take(250))
        assertEquals(1, reloadCount)
        url?.let { NSFileManager.defaultManager.removeItemAtURL(it, null) }
    }

    private fun testSnapshot(): WidgetSnapshot {
        val today = LocalDate(2026, 12, 8)
        val day = WidgetDay(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = today,
                lunar = LunarDate(30, 10, 2026, false),
                dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.HORSE),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            goodHours = listOf(Chi.TIGER, Chi.DRAGON),
            items = emptyList(),
            quote = DailyQuote("1", "Test quote", "Source", "daily"),
        )
        val cell = MonthCell(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = today,
                lunar = LunarDate(30, 10, 2026, false),
                dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.HORSE),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            isInMonth = true,
            isToday = true,
            hasAnniversary = false,
            hasOccasion = false,
            isDayOff = false,
        )
        val month = MonthGrid(
            year = 2026,
            month = 12,
            weeks = 5,
            cells = listOf(cell),
            lunarMonths = emptyList(),
        )
        return WidgetSnapshot(
            today = today,
            days = listOf(day),
            months = listOf(month),
            countdown = null,
            settings = WidgetSettings(
                styles = mapOf(
                    WidgetRender.TYPE_DAY_SMALL to WidgetRender.DEFAULT_STYLE,
                    WidgetRender.TYPE_DAY_WIDE to WidgetRender.DEFAULT_STYLE,
                    WidgetRender.TYPE_MONTH to WidgetRender.DEFAULT_STYLE,
                    WidgetRender.TYPE_COUNTDOWN to WidgetRender.DEFAULT_STYLE,
                ),
                wideMode = "hours",
                countdownTarget = "auto",
            ),
        )
    }

    private fun testSnapshotWithoutQuote(): WidgetSnapshot {
        val today = LocalDate(2026, 12, 8)
        val day = WidgetDay(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = today,
                lunar = LunarDate(30, 10, 2026, false),
                dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.HORSE),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            goodHours = listOf(Chi.TIGER, Chi.DRAGON),
            items = emptyList(),
            quote = null,
        )
        return WidgetSnapshot(
            today = today,
            days = listOf(day),
            months = emptyList(),
            countdown = null,
            settings = WidgetSettings(
                styles = mapOf(WidgetRender.TYPE_DAY_SMALL to WidgetRender.DEFAULT_STYLE),
                wideMode = "hours",
                countdownTarget = "auto",
            ),
        )
    }
}
