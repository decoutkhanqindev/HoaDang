package com.decoutkhanqindev.hoadang.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.decoutkhanqindev.hoadang.core.data.di.filesDirQualifier
import com.decoutkhanqindev.hoadang.core.database.appDatabaseBuilder
import com.decoutkhanqindev.hoadang.core.datastore.createPreferencesDataStore
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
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
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import com.decoutkhanqindev.hoadang.shared.navigation.LaunchRequest
import com.decoutkhanqindev.hoadang.shared.navigation.allowedFromOutside
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

fun initKoinIos() {
    initKoin(iosPlatformModule())
}

fun MainViewController(launchTarget: String? = null) = ComposeUIViewController {
    App(launchTarget?.let(LaunchTarget::decode)?.allowedFromOutside()?.let(::LaunchRequest))
}

@OptIn(ExperimentalForeignApi::class)
internal fun iosPlatformModule(): Module = module {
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
}
