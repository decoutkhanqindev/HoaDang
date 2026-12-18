package com.decoutkhanqindev.hoadang.shared

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.haptic.IosHapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.IosMotionManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.IosPermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.screen.IosScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.settings.IosSystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.IosAppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.share.IosShareManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.platform.sound.IosSoundManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.IosFileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.bell.IosBellManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.IosReminderManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.IosPortraitManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.widget.IosWidgetManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import com.decoutkhanqindev.hoadang.shared.navigation.LaunchRequest
import com.decoutkhanqindev.hoadang.shared.navigation.allowedFromOutside
import com.decoutkhanqindev.hoadang.shared.widget.widgetLaunchTarget
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.module.Module
import org.koin.dsl.binds
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURLComponents
import platform.Foundation.NSURLQueryItem
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController
import kotlin.coroutines.resume

fun initKoinIos(widgetCenter: WidgetCenterBridge) {
    initKoin(iosPlatformModule(widgetCenter))
    IosEntryPoints.onAppLaunched()
}

fun MainViewController(launchTarget: String? = null): UIViewController {
    launchTarget?.let(LaunchTarget::decode)?.allowedFromOutside()?.let { IosEntryPoints.launchTargets.value = it }
    val content = ComposeUIViewController {
        val target by IosEntryPoints.launchTargets.collectAsStateWithLifecycle()
        val launchRequest = remember(target) { target?.let(::LaunchRequest) }
        val systemFontScale by IosEntryPoints.systemFontScale.collectAsStateWithLifecycle()
        App(
            launchRequest = launchRequest,
            onLaunchRequestHandled = { IosEntryPoints.launchTargets.value = null },
            systemFontScale = systemFontScale,
        )
    }
    return StatusBarHostViewController(content).also(IosEntryPoints::attachStatusBar)
}

fun openWidgetUrl(url: String) {
    val items = NSURLComponents.componentsWithString(url)?.queryItems.orEmpty().filterIsInstance<NSURLQueryItem>()
    val type = items.firstOrNull { it.name == WIDGET_QUERY_TYPE }?.value ?: return
    val target = items.firstOrNull { it.name == WIDGET_QUERY_TARGET }?.value?.let(LaunchTarget::decode)?.allowedFromOutside() ?: return
    IosEntryPoints.openWidget(type, target)
}

private const val WIDGET_QUERY_TYPE = "type"
private const val WIDGET_QUERY_TARGET = "target"

@OptIn(ExperimentalForeignApi::class)
internal fun iosPlatformModule(widgetCenter: WidgetCenterBridge): Module = module {
    single { appDatabaseBuilder() }
    single { createPreferencesDataStore() }
    single(filesDirQualifier) {
        val documents = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null,
        )
        requireNotNull(documents?.path)
    }
    single { NotificationLimits(horizonDays = 400, pendingBudget = 64, repeatingBellBudget = 32) }
    single<HapticManager> { IosHapticManager() }
    single<MotionManager> { IosMotionManager() }
    single<PermissionManager> { IosPermissionManager() }
    single<SystemSettingsManager> { IosSystemSettingsManager() }
    single<ShareManager> { IosShareManager() }
    single<ScreenAwakeManager> { IosScreenAwakeManager() }
    single<SoundManager> { IosSoundManager() }
    single<FileTransferManager> { IosFileTransferManager() }
    single<AppInfoManager> { IosAppInfoManager() }
    single { IosReminderManager(get(), get()) } binds arrayOf(ReminderManager::class, ReminderScheduler::class)
    single { IosBellManager(get(), get()) } binds arrayOf(BellManager::class, BellScheduler::class)
    single { IosPortraitManager(get(filesDirQualifier)) } binds arrayOf(PortraitManager::class, PortraitStorage::class)
    single {
        IosWidgetManager(
            buildSnapshot = get<BuildWidgetSnapshotUseCase>()::invoke,
            launchTargetOf = { snapshot, type, date -> snapshot.widgetLaunchTarget(type, date).encode() },
            reloadAll = widgetCenter::reloadAllTimelines,
            currentKinds = { suspendCancellableCoroutine { c -> widgetCenter.currentKinds { c.resume(it.toSet()) } } },
        )
    } binds arrayOf(WidgetManager::class, WidgetUpdater::class)
}
