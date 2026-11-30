package com.decoutkhanqindev.hoadang.shared.di

import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.LogAnalytics
import org.koin.dsl.module
import kotlin.time.Clock

val commonModule = module {
    single<Clock> { Clock.System }
    single<Analytics> { LogAnalytics() }
}
