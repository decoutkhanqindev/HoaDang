package com.decoutkhanqindev.hoadang.core.ui

import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnalyticsExtTest {
    private class FakeAnalytics : Analytics {
        val events = mutableListOf<Pair<String, Map<String, Any?>>>()

        override fun track(event: String, params: Map<String, Any?>) {
            events += event to params
        }
    }

    private val analytics = FakeAnalytics()
    private val bell = MindfulnessSettings(
        isEnabled = true,
        intervalMinutes = 30,
        windowStart = LocalTime(7, 0),
        windowEnd = LocalTime(21, 0),
        days = DayOfWeek.entries.toSet(),
        bellId = "bell_small",
        skipUntil = null,
    )

    private fun scheduleSet(intervalMinutes: Int, windowHours: Int) =
        "bell_schedule_set" to mapOf<String, Any?>("interval_min" to intervalMinutes, "window_hours" to windowHours)

    @Test
    fun `each changed reading setting is one event with its new value`() {
        val before = ReaderSettings()
        analytics.trackReadingSettingsChange(
            before,
            before.copy(fontStep = 4, background = ReaderBackground.DARK, lineSpacing = ReaderLineSpacing.EXTRA_WIDE, isKeepScreenOn = false),
        )

        assertEquals(
            listOf(
                "reading_settings_change" to mapOf<String, Any?>("setting" to "font_step", "value" to 4),
                "reading_settings_change" to mapOf<String, Any?>("setting" to "background", "value" to "dark"),
                "reading_settings_change" to mapOf<String, Any?>("setting" to "line_spacing", "value" to "extra_wide"),
                "reading_settings_change" to mapOf<String, Any?>("setting" to "keep_screen_on", "value" to false),
            ),
            analytics.events,
        )
    }

    @Test
    fun `unchanged reading settings send nothing`() {
        analytics.trackReadingSettingsChange(ReaderSettings(), ReaderSettings())

        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `turning the bell on or changing its interval or window sends the schedule`() {
        analytics.trackBellScheduleSet(bell.copy(isEnabled = false), bell)
        analytics.trackBellScheduleSet(bell, bell.copy(intervalMinutes = 45))
        analytics.trackBellScheduleSet(bell, bell.copy(windowStart = LocalTime(9, 0)))
        analytics.trackBellScheduleSet(bell, bell.copy(windowEnd = LocalTime(20, 0)))

        assertEquals(listOf(scheduleSet(30, 14), scheduleSet(45, 14), scheduleSet(30, 12), scheduleSet(30, 13)), analytics.events)
    }

    @Test
    fun `a bell that is off or keeps its interval and window sends nothing`() {
        analytics.trackBellScheduleSet(bell, bell.copy(isEnabled = false))
        analytics.trackBellScheduleSet(bell.copy(isEnabled = false), bell.copy(isEnabled = false, intervalMinutes = 45))
        analytics.trackBellScheduleSet(bell, bell.copy(bellId = "khanh", days = setOf(DayOfWeek.MONDAY)))

        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `window hours cross midnight and a full day is 24`() {
        val off = bell.copy(isEnabled = false)
        analytics.trackBellScheduleSet(off, bell.copy(windowStart = LocalTime(22, 0), windowEnd = LocalTime(2, 0)))
        analytics.trackBellScheduleSet(off, bell.copy(windowStart = LocalTime(7, 0), windowEnd = LocalTime(7, 0)))
        analytics.trackBellScheduleSet(off, bell.copy(windowStart = LocalTime(7, 0), windowEnd = LocalTime(20, 40)))

        assertEquals(listOf(scheduleSet(30, 4), scheduleSet(30, 24), scheduleSet(30, 14)), analytics.events)
    }
}
