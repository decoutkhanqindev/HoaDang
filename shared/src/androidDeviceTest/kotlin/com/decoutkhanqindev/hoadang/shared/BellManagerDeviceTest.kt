package com.decoutkhanqindev.hoadang.shared

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import android.Manifest
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
class BellManagerDeviceTest {
    private class NoMindfulness : MindfulnessSettingsRepository {
        override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = flow { emit(mindfulnessSettings()) }

        override suspend fun mindfulnessSettings(): MindfulnessSettings = MindfulnessSettings(
            isEnabled = false,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_small",
            skipUntil = null,
        )

        override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) = Unit

        override suspend fun skipMindfulnessUntil(date: LocalDate) = Unit
    }

    private class Granted : PermissionManager {
        override val notification: StateFlow<PermissionStatus> = MutableStateFlow(PermissionStatus.GRANTED)
        override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true)

        override suspend fun requestNotification(): PermissionStatus = PermissionStatus.GRANTED
    }

    @Test
    fun `session bells still fire without the exact alarm permission and post on the alarm channel`() = runTest(timeout = 6.minutes) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        val manager = AndroidBellManager(
            context = context,
            planBells = PlanBellsUseCase(NoMindfulness(), NotificationLimits(horizonDays = 60, pendingBudget = null, repeatingBellBudget = null)),
            notificationIcon = android.R.drawable.ic_dialog_info,
            permissionManager = Granted(),
        )
        val fired = Channel<Pair<Intent, Long>>(Channel.UNLIMITED)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                fired.trySend(intent to System.currentTimeMillis())
            }
        }
        val filter = IntentFilter(AndroidBellManager.ACTION_BELL).apply { addDataScheme("hoadang") }
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        try {
            val endAt = Clock.System.now() + 2.minutes
            manager.scheduleSessionBells(endAt, durationMinutes = 2, intervalMinutes = 1, intervalBellId = "bell_small", endBellId = "khanh")

            val lateness = mutableListOf<Long>()
            withContext(Dispatchers.Default) {
                withTimeout(270.seconds) {
                    repeat(2) {
                        val (intent, receivedAt) = fired.receive()
                        lateness += receivedAt - intent.getLongExtra("bell_at", receivedAt)
                        manager.ring(intent)
                    }
                }
            }

            val channels = context.getSystemService(NotificationManager::class.java).activeNotifications.map { it.notification.channelId }
            assertEquals(listOf("bell_session_khanh"), channels)
            log("BellManagerDeviceTest").i { "Session bell lateness $lateness ms" }
            assertTrue(lateness.all { it in 0..150_000 }, "lateness $lateness")
        } finally {
            context.unregisterReceiver(receiver)
            manager.cancelSessionBells()
        }
    }
}
