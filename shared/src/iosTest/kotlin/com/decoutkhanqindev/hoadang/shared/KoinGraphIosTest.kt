package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.WidgetSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.BackupViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.ContentInfoViewModel
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ImportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.CheckContentUpdateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeleteDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeletePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestoreDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestorePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SavePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.RescheduleRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SkipMindfulnessBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.SaveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.FestivalRemindersViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.SutraListViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailViewModel
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KoinGraphIosTest {
    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun `the ios graph resolves everything except the ports built in M4 group 2 and M-iOS`() {
        val koin = initKoin(iosPlatformModule()).koin
        val declared = koin.instanceRegistry.instances.values.map { it.beanDefinition.primaryType }.toSet()
        assertTrue(PermissionManager::class in declared)
        koin.loadModules(listOf(module { single<PermissionManager> { GrantedPermissionManager() } }), allowOverride = true)

        assertEquals(UNBUILT_ON_IOS, koin.unresolved(graphTypes))
        koin.get<DayDetailViewModel> { parametersOf("2026-12-01") }
        koin.get<PrayerViewModel> { parametersOf(PrayerArgs("van_khan_mung1", null, null, "category")) }
        koin.get<SutraListViewModel> { parametersOf("kinh") }
        koin.get<SutraViewModel> { parametersOf("kinh_a_di_da") }
    }

    private class GrantedPermissionManager : PermissionManager {
        override val notification: StateFlow<PermissionStatus> = MutableStateFlow(PermissionStatus.GRANTED)
        override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true)

        override suspend fun requestNotification(): PermissionStatus = PermissionStatus.GRANTED
    }

    companion object {
        private val UNBUILT_ON_IOS = setOf(
            ImportBackupUseCase::class,
            CheckContentUpdateUseCase::class,
            DeleteDeceasedUseCase::class,
            RestoreDeceasedUseCase::class,
            SaveDeceasedUseCase::class,
            DeletePersonalEventUseCase::class,
            SavePersonalEventUseCase::class,
            RestorePersonalEventUseCase::class,
            ScreenAwakeManager::class,
            FileTransferManager::class,
            SoundManager::class,
            BellManager::class,
            PortraitManager::class,
            WidgetManager::class,
            SkipMindfulnessBellsUseCase::class,
            SaveMindfulnessSettingsUseCase::class,
            SaveReminderSettingsUseCase::class,
            RescheduleRemindersUseCase::class,
            ToggleOccasionReminderUseCase::class,
            NotificationSettingsViewModel::class,
            FestivalRemindersViewModel::class,
            BackupViewModel::class,
            ContentInfoViewModel::class,
            WidgetSettingsViewModel::class,
            SaveWidgetSettingsUseCase::class,
        )
    }
}
