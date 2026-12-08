package com.decoutkhanqindev.hoadang.shared

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.decoutkhanqindev.hoadang.core.data.di.filesDirQualifier
import com.decoutkhanqindev.hoadang.core.database.appDatabaseBuilder
import com.decoutkhanqindev.hoadang.core.datastore.createPreferencesDataStore
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.haptic.AndroidHapticManager
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.AndroidMotionManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.AndroidPermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.AndroidPortraitManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderManager
import com.decoutkhanqindev.hoadang.core.platform.screen.AndroidScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.settings.AndroidSystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AndroidAppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.share.AndroidShareManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.platform.sound.AndroidSoundManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.AndroidFileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.widget.AndroidWidgetManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import com.decoutkhanqindev.hoadang.shared.navigation.LaunchRequest
import com.decoutkhanqindev.hoadang.shared.navigation.allowedFromOutside
import com.decoutkhanqindev.hoadang.shared.navigation.toLaunchTarget
import org.koin.core.module.Module
import org.koin.dsl.binds
import org.koin.dsl.module

fun initKoin(context: Context, notificationIcon: Int) {
    initKoin(androidPlatformModule(context.applicationContext, notificationIcon))
}

@Composable
fun App(launchIntent: Intent?, onLaunchIntentHandled: () -> Unit) {
    val launchRequest = remember(launchIntent) { launchIntent?.launchTarget()?.let(::LaunchRequest) }
    App(launchRequest, onLaunchIntentHandled)
}

internal fun Intent.launchTarget(): LaunchTarget? =
    (
        getStringExtra(LaunchTarget.EXTRA_KEY)?.let(LaunchTarget::decode)
            ?: getStringExtra(NotificationLink.EXTRA_KEY)?.let(NotificationLink::decode)?.toLaunchTarget()
        )?.allowedFromOutside()

internal fun androidPlatformModule(context: Context, notificationIcon: Int): Module = module {
    single { appDatabaseBuilder(context) }
    single { createPreferencesDataStore(context) }
    single(filesDirQualifier) { context.filesDir.absolutePath }
    single { NotificationLimits(horizonDays = 60, pendingBudget = null, repeatingBellBudget = null) }
    single { AndroidActivityBridge() }
    single<HapticManager> { AndroidHapticManager(get()) }
    single<MotionManager> { AndroidMotionManager(context) }
    single<PermissionManager> { AndroidPermissionManager(context, get()) }
    single<SystemSettingsManager> { AndroidSystemSettingsManager(context) }
    single<ShareManager> { AndroidShareManager(context) }
    single<ScreenAwakeManager> { AndroidScreenAwakeManager(get()) }
    single<FileTransferManager> { AndroidFileTransferManager(context, get()) }
    single<SoundManager> { AndroidSoundManager(context) }
    single { AndroidReminderManager(context, get(), notificationIcon, get()) } binds
        arrayOf(ReminderManager::class, ReminderScheduler::class)
    single { AndroidBellManager(context, get(), notificationIcon, get()) } binds
        arrayOf(BellManager::class, BellScheduler::class)
    single { AndroidPortraitManager(context, get()) } binds arrayOf(PortraitManager::class, PortraitStorage::class)
    single { AndroidWidgetManager(context, get<BuildWidgetSnapshotUseCase>()::invoke) } binds
        arrayOf(WidgetManager::class, WidgetUpdater::class)
    single<AppInfoManager> { AndroidAppInfoManager(context) }
}
