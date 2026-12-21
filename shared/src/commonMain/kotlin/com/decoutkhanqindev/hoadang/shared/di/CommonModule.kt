package com.decoutkhanqindev.hoadang.shared.di

import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.LogAnalytics
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import org.koin.dsl.module
import kotlin.time.Clock

internal val commonModule = module {
    single<Clock> { Clock.System }
    single<Analytics> {
        val dataStoreManager = get<DataStoreManager>()
        LogAnalytics(isEnabled = { dataStoreManager.appShell.value?.isAnalyticsEnabled == true })
    }
    single { SystemBarsManager() }
}
