package com.decoutkhanqindev.hoadang.shared

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Intent
import android.media.AudioAttributes
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@RunWith(AndroidJUnit4::class)
class BellManagerHostTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val now = Instant.parse("2026-12-02T03:00:00Z")
    private val clock = object : Clock {
        override fun now(): Instant = now
    }

    private class Settings(var value: MindfulnessSettings) : MindfulnessSettingsRepository {
        override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = flow { emit(mindfulnessSettings()) }

        override suspend fun mindfulnessSettings(): MindfulnessSettings = value

        override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) {
            value = settings
        }

        override suspend fun skipMindfulnessUntil(date: LocalDate) {
            value = value.copy(skipUntil = date)
        }
    }

    private class Granted : PermissionManager {
        override val notification: StateFlow<PermissionStatus> = MutableStateFlow(PermissionStatus.GRANTED)
        override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true)

        override suspend fun requestNotification(): PermissionStatus = PermissionStatus.GRANTED
    }

    private val settings = Settings(
        MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 30,
            windowStart = LocalTime(0, 0),
            windowEnd = LocalTime(23, 59),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_small",
            skipUntil = null,
        ),
    )

    private val manager = AndroidBellManager(
        context = context,
        planBells = PlanBellsUseCase(settings, NotificationLimits(horizonDays = 60, pendingBudget = null, repeatingBellBudget = null)),
        notificationIcon = android.R.drawable.ic_dialog_info,
        permissionManager = Granted(),
        clock = clock,
    )

    @Before
    fun setUp() {
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
    }

    private fun scheduledIntents(): List<Intent> =
        shadowOf(alarmManager).scheduledAlarms.map { shadowOf(it.operation).savedIntent }

    @Test
    fun `the next mindfulness bell is set and turning bells off cancels it`() = runTest {
        manager.reschedule()
        assertEquals(listOf("mindfulness"), scheduledIntents().map { it.data?.lastPathSegment })

        manager.apply(BellPlan(nextAt = null, dailyMarks = emptyList(), bellId = "bell_small", isThinned = false))
        assertEquals(emptyList(), scheduledIntents())
    }

    @Test
    fun `a mindfulness alarm posts the bell with the skip action and sets the next bell`() = runTest {
        manager.reschedule()
        val alarm = scheduledIntents().single()

        manager.ring(alarm)

        val posted = shadowOf(notificationManager).allNotifications.single()
        assertEquals("bell_mindfulness_bell_small", posted.channelId)
        val channel = notificationManager.getNotificationChannel(posted.channelId)
        assertEquals(AudioAttributes.USAGE_NOTIFICATION_EVENT, channel.audioAttributes.usage)
        assertTrue(channel.sound != null)
        val skip = posted.actions.single()
        assertEquals("Tắt hôm nay", skip.title.toString())
        assertTrue(manager.isSkipToday(shadowOf(skip.actionIntent).savedIntent))
        assertEquals(1, scheduledIntents().size)
    }

    @Test
    fun `session bells ring on the alarm channel and stay silent while the meditation screen shows`() = runTest {
        manager.scheduleSessionBells(
            endAt = now + 20.minutes,
            durationMinutes = 20,
            intervalMinutes = 5,
            intervalBellId = "bell_small",
            endBellId = "khanh",
        )
        val alarms = scheduledIntents()
        assertEquals(4, alarms.size)

        manager.ring(alarms.single { it.data?.lastPathSegment == "3" })
        val end = shadowOf(notificationManager).allNotifications.single()
        assertEquals("bell_session_khanh", end.channelId)
        assertEquals(AudioAttributes.USAGE_ALARM, notificationManager.getNotificationChannel(end.channelId).audioAttributes.usage)

        manager.setSessionScreenVisible(true)
        manager.ring(alarms.single { it.data?.lastPathSegment == "0" })
        assertEquals("bell_session_silent", shadowOf(notificationManager).allNotifications.single().channelId)

        manager.cancelSessionBells()
        assertEquals(emptyList(), scheduledIntents())
    }
}
