package com.decoutkhanqindev.hoadang.shared

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.decoutkhanqindev.hoadang.core.data.di.filesDirQualifier
import com.decoutkhanqindev.hoadang.core.database.appDatabaseBuilder
import com.decoutkhanqindev.hoadang.core.datastore.createPreferencesDataStore
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import org.koin.core.module.Module
import org.koin.dsl.module

fun initKoin(context: Context) {
    initKoin(androidPlatformModule(context.applicationContext))
}

@Composable
fun App(intent: Intent) {
    val launchTarget = remember(intent) {
        intent.getStringExtra(LaunchTarget.EXTRA_KEY)?.let(LaunchTarget::decode)
    }
    App(launchTarget)
}

internal fun androidPlatformModule(context: Context): Module = module {
    single { appDatabaseBuilder(context) }
    single { createPreferencesDataStore(context) }
    single(filesDirQualifier) { context.filesDir.absolutePath }
    single { NotificationLimits(horizonDays = 60, pendingBudget = null, repeatingBellBudget = null) }
}
