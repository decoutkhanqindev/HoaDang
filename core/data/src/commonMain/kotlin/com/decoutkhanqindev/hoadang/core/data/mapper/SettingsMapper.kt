package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.datastore.model.AppShellPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.MeditationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.NotificationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetStylePrefs
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.datetime.DayOfWeek

private const val INTEREST_PRACTICE = "practice"

internal fun AppShellPrefs.toDomain(): AppShellSettings = AppShellSettings(
    isOnboardingDone = isOnboardingDone,
    isPracticeFirst = interest == INTEREST_PRACTICE,
    reminderCardHiddenUntil = reminderCardHiddenUntil,
)

internal fun NotificationPrefs.toDomain(): ReminderSettings = ReminderSettings(
    isMoonDaysEnabled = isMoonDaysEnabled,
    moonDayTime = moonDayTime,
    isMoonDayMorningEnabled = isMoonDayMorningEnabled,
    isOccasionsEnabled = isOccasionsEnabled,
    occasionEnabled = occasionEnabled,
    occasionDaysBefore = occasionDaysBefore,
    occasionTime = occasionTime,
    isAnniversariesEnabled = isAnniversariesEnabled,
)

internal fun MeditationPrefs.toDomain(): MindfulnessSettings = MindfulnessSettings(
    isEnabled = isMindfulnessEnabled,
    intervalMinutes = mindfulnessIntervalMinutes,
    windowStart = windowStart,
    windowEnd = windowEnd,
    days = days.filter { it in 1..7 }.map { DayOfWeek(it) }.toSet(),
    bellId = mindfulnessBellId,
    skipUntil = skipUntil,
)

internal fun WidgetPrefs.toDomain(): WidgetSettings = WidgetSettings(
    styles = styles.mapValues { (_, style) -> style.toDomain() },
    wideMode = wideMode,
    countdownTarget = countdownTarget,
)

internal fun WidgetStylePrefs.toDomain(): WidgetStyle = WidgetStyle(
    background = background,
    opacity = opacity,
    textColor = textColor,
    textSize = textSize,
    isEventLineVisible = isEventLineVisible,
)
