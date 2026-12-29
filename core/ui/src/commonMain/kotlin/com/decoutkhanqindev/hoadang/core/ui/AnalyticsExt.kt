package com.decoutkhanqindev.hoadang.core.ui

import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

private const val EVENT_READING_SETTINGS_CHANGE = "reading_settings_change"
private const val EVENT_BELL_SCHEDULE_SET = "bell_schedule_set"
private const val SECONDS_PER_HOUR = 3_600
private const val SECONDS_PER_DAY = 86_400

fun Analytics.trackReadingSettingsChange(before: ReaderSettings, after: ReaderSettings) {
    if (before.fontStep != after.fontStep) trackReadingSetting("font_step", after.fontStep)
    if (before.background != after.background) trackReadingSetting("background", after.background.name.lowercase())
    if (before.lineSpacing != after.lineSpacing) trackReadingSetting("line_spacing", after.lineSpacing.name.lowercase())
    if (before.isKeepScreenOn != after.isKeepScreenOn) trackReadingSetting("keep_screen_on", after.isKeepScreenOn)
}

fun Analytics.trackBellScheduleSet(before: MindfulnessSettings, after: MindfulnessSettings) {
    val isSameSchedule = before.isEnabled && before.intervalMinutes == after.intervalMinutes &&
        before.windowStart == after.windowStart && before.windowEnd == after.windowEnd
    if (!after.isEnabled || isSameSchedule) return
    track(
        EVENT_BELL_SCHEDULE_SET,
        mapOf("interval_min" to after.intervalMinutes, "window_hours" to windowHours(after.windowStart, after.windowEnd)),
    )
}

private fun Analytics.trackReadingSetting(setting: String, value: Any) {
    track(EVENT_READING_SETTINGS_CHANGE, mapOf("setting" to setting, "value" to value))
}

private fun windowHours(start: LocalTime, end: LocalTime): Int {
    val seconds = end.toSecondOfDay() - start.toSecondOfDay()
    return ((if (seconds <= 0) seconds + SECONDS_PER_DAY else seconds) / SECONDS_PER_HOUR.toDouble()).roundToInt()
}
