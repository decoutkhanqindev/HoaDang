package com.decoutkhanqindev.hoadang.feature.settings.di

import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.AboutViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.BackupViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.ContentInfoViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.DevoteeInfoViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.DisplaySettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.SettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.WidgetSettingsViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureSettingsModule = module {
    viewModel {
        SettingsViewModel(
            observeDisplaySettingsUseCase = get(),
            observeAppShellSettingsUseCase = get(),
            observeReminderSettingsUseCase = get(),
            observeMindfulnessSettingsUseCase = get(),
            observeDevoteeInfoUseCase = get(),
            getContentInfoUseCase = get(),
            toggleAnalyticsUseCase = get(),
            permissionManager = get(),
            widgetManager = getOrNull(),
            appInfoManager = get(),
            analytics = get(),
        )
    }
    viewModel {
        DisplaySettingsViewModel(
            observeDisplaySettingsUseCase = get(),
            saveDisplaySettingsUseCase = get(),
            observeReaderSettingsUseCase = get(),
            saveReaderSettingsUseCase = get(),
            getCalendarDayUseCase = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        NotificationSettingsViewModel(
            observeReminderSettingsUseCase = get(),
            saveReminderSettingsUseCase = get(),
            observeMindfulnessSettingsUseCase = get(),
            saveMindfulnessSettingsUseCase = get(),
            getReminderOccasionsUseCase = get(),
            permissionManager = get(),
            analytics = get(),
        )
    }
    viewModel {
        DevoteeInfoViewModel(
            observeDevoteeInfoUseCase = get(),
            getDevoteeLineUseCase = get(),
            saveDevoteeInfoUseCase = get(),
        )
    }
    viewModel {
        BackupViewModel(
            observeBackupCountsUseCase = get(),
            exportBackupUseCase = get(),
            readBackupSummaryUseCase = get(),
            importBackupUseCase = get(),
            recordBackupExportUseCase = get(),
            fileTransferManager = get(),
            appInfoManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        ContentInfoViewModel(
            getContentInfoUseCase = get(),
            checkContentUpdateUseCase = get(),
        )
    }
    viewModel {
        AboutViewModel(
            appInfoManager = get(),
            getContentInfoUseCase = get(),
        )
    }
    viewModel {
        WidgetSettingsViewModel(
            observeWidgetSettingsUseCase = get(),
            saveWidgetSettingsUseCase = get(),
            buildWidgetSnapshotUseCase = get(),
            getCountdownTargetsUseCase = get(),
            widgetManager = getOrNull(),
            appInfoManager = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
