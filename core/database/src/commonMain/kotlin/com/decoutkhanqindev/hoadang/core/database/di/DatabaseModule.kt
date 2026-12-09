package com.decoutkhanqindev.hoadang.core.database.di

import androidx.room3.RoomDatabase
import com.decoutkhanqindev.hoadang.core.database.AppDatabase
import com.decoutkhanqindev.hoadang.core.database.createAppDatabase
import org.koin.dsl.module

val databaseModule = module {
    single { createAppDatabase(get<RoomDatabase.Builder<AppDatabase>>()) }
    single { get<AppDatabase>().deceasedDao() }
    single { get<AppDatabase>().personalEventDao() }
    single { get<AppDatabase>().offeringCheckDao() }
    single { get<AppDatabase>().customOfferingDao() }
    single { get<AppDatabase>().readingStateDao() }
    single { get<AppDatabase>().practiceSessionDao() }
    single { get<AppDatabase>().contentFtsDao() }
}
