package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.datastore.model.ActiveMeditation
import com.decoutkhanqindev.hoadang.core.datastore.model.AppShellPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.MeditationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.NotificationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetStylePrefs
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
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
    isAnalyticsEnabled = isAnalyticsEnabled,
    lastExportedAt = lastExportedAt,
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

internal fun MeditationPrefs.toMeditationSettings(): MeditationSettings = MeditationSettings(
    durationMinutes = durationMinutes,
    startBellId = startBellId,
    isIntervalEnabled = isIntervalBellEnabled,
    intervalMinutes = intervalBellMinutes,
    intervalBellId = intervalBellId,
    endBellId = endBellId,
    isPrepareEnabled = isPrepareEnabled,
)

internal fun ActiveMeditation.toDomain(): MeditationSession = MeditationSession(
    startedAt = startedAt,
    plannedSeconds = plannedSeconds,
    pausedAt = pausedAt,
    pausedTotalSeconds = pausedTotalSeconds,
)

internal fun MeditationSession.toPrefs(): ActiveMeditation = ActiveMeditation(
    startedAt = startedAt,
    plannedSeconds = plannedSeconds,
    pausedAt = pausedAt,
    pausedTotalSeconds = pausedTotalSeconds,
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

internal fun WidgetSettings.toPrefs(): WidgetPrefs = WidgetPrefs(
    styles = styles.mapValues { (_, style) -> style.toPrefs() },
    wideMode = wideMode,
    countdownTarget = countdownTarget,
)

internal fun WidgetStyle.toPrefs(): WidgetStylePrefs = WidgetStylePrefs(
    background = background,
    opacity = opacity,
    textColor = textColor,
    textSize = textSize,
    isEventLineVisible = isEventLineVisible,
)
