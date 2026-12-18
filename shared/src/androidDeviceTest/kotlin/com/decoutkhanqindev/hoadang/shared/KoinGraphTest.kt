package com.decoutkhanqindev.hoadang.shared

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.SearchPrayersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderChannel
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderContent
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderManager
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.shared.di.appModules
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class KoinGraphTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun shell(command: String) {
        instrumentation.uiAutomation.executeShellCommand(command).use { descriptor ->
            java.io.FileInputStream(descriptor.fileDescriptor).use { it.readBytes() }
        }
    }

    @Test
    fun `the real graph resolves the data layer the managers and the use cases run`() = runTest {
        val today = LocalDate(2026, 12, 16)

        koin.get<DataStoreManager>()
        koin.get<CalendarRepository>()
        koin.get<DeceasedRepository>()
        koin.get<PersonalEventRepository>()
        koin.get<OccasionRepository>()
        koin.get<PrayerRepository>()
        koin.get<SutraRepository>()
        koin.get<ReadingStateRepository>()
        koin.get<PracticeRepository>()
        koin.get<ContentRepository>()
        koin.get<BackupRepository>()
        koin.get<ReminderSettingsRepository>()
        koin.get<AppShellSettingsRepository>()
        koin.get<MeditationSettingsRepository>()
        koin.get<MindfulnessSettingsRepository>()
        koin.get<WidgetSettingsRepository>()
        koin.get<PlanRemindersUseCase>()
        koin.get<PlanBellsUseCase>()
        koin.get<BuildWidgetSnapshotUseCase>()
        koin.get<HapticManager>()
        koin.get<MotionManager>()
        koin.get<PermissionManager>()
        koin.get<SystemSettingsManager>()
        koin.get<ShareManager>()
        assertSame(koin.get<ReminderManager>(), koin.get<ReminderScheduler>())

        assertEquals(today, koin.get<GetCalendarDayUseCase>().invoke(today).getOrThrow().day.date)
        val grid = koin.get<ObserveMonthGridUseCase>().invoke(2026, 12, today).first()
        assertTrue(grid.cells.single { it.isToday }.day.date == today)
        assertEquals(listOf("van_khan_ram"), koin.get<SearchPrayersUseCase>().invoke("rằm").getOrThrow().map { it.id })
    }

    @Test
    fun `a reminder is posted on its channel with the sutra button`() = runTest {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        val content = ReminderContent(
            id = "moon_day_eve:2026-12-09",
            atEpochMillis = 0,
            title = "Mai là mùng 1 tháng 11, thứ Tư",
            body = "Chạm để mở văn khấn mùng 1.",
            channel = ReminderChannel.MOON_DAYS,
            link = NotificationLink.Target(NotificationTarget.Prayer("van_khan_mung1", LocalDate(2026, 12, 9))),
            hasSutraAction = true,
        )

        koin.get<AndroidReminderManager>().show(content)

        val posted = context.getSystemService(NotificationManager::class.java).activeNotifications
            .firstOrNull { it.id == content.id.hashCode() }
        assertNotNull(posted)
        assertEquals(ReminderChannel.MOON_DAYS.id, posted.notification.channelId)
        assertEquals(content.title, posted.notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Tụng kinh", posted.notification.actions.single().title.toString())
        assertEquals("Nhắc mùng 1, rằm", context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(ReminderChannel.MOON_DAYS.id).name.toString())
    }

    @Test
    fun `motion level follows animator scale and power save`() = runTest {
        val motion = koin.get<MotionManager>()
        try {
            shell("settings put global animator_duration_scale 0")
            assertEquals(MotionLevel.MINIMAL, motion.level.first { it == MotionLevel.MINIMAL })
            shell("settings put global animator_duration_scale 1")
            shell("cmd battery unplug")
            shell("cmd power set-mode 1")
            assertEquals(MotionLevel.REDUCED, motion.level.first { it == MotionLevel.REDUCED })
            shell("cmd power set-mode 0")
            val idle = if (Build.VERSION.SDK_INT == Build.VERSION_CODES.R) MotionLevel.REDUCED else MotionLevel.FULL
            assertEquals(idle, motion.level.first { it == idle })
        } finally {
            shell("settings put global animator_duration_scale 1")
            shell("cmd power set-mode 0")
            shell("cmd battery reset")
        }
    }

    companion object {
        private val koin: Koin by lazy {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            koinApplication { modules(appModules(androidPlatformModule(context, android.R.drawable.ic_dialog_info))) }.koin
        }
    }
}
