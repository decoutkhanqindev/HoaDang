package com.decoutkhanqindev.hoadang.core.content.di

import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import org.koin.dsl.module

val contentModule = module {
    single { ContentPackLoader() }
}
