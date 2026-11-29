package com.decoutkhanqindev.hoadang.core.datastore.di

import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import org.koin.dsl.module

val datastoreModule = module {
    single { DataStoreManager(get()) }
}
