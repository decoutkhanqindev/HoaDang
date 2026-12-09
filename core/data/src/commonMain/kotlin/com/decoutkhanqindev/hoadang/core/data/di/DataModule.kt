package com.decoutkhanqindev.hoadang.core.data.di

import com.decoutkhanqindev.hoadang.core.data.repository.AppShellSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.BackupRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.CalendarRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ContentRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.DeceasedRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.DevoteeSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.DisplaySettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.MeditationSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.MindfulnessSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PracticeSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository
import com.decoutkhanqindev.hoadang.core.data.repository.OccasionRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PersonalEventRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PracticeRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PrayerRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ReaderSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ReadingStateRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ReminderSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.SutraRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.WidgetSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.search.ContentIndexer
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DisplaySettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReaderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.SYSTEM
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named
import org.koin.dsl.module

val filesDirQualifier: Qualifier = named("files_dir")

val dataModule = module {
    single { ContentIndexer(get(), get()) }
    single<CalendarRepository> { CalendarRepositoryImpl(get()) }
    single<DeceasedRepository> { DeceasedRepositoryImpl(get()) }
    single<PersonalEventRepository> { PersonalEventRepositoryImpl(get()) }
    single<OccasionRepository> { OccasionRepositoryImpl(get(), get(), get()) }
    single<PrayerRepository> { PrayerRepositoryImpl(get(), get(), get()) }
    single<SutraRepository> { SutraRepositoryImpl(get(), get(), get()) }
    single<ReadingStateRepository> { ReadingStateRepositoryImpl(get()) }
    single<PracticeRepository> { PracticeRepositoryImpl(get(), get()) }
    single<ContentRepository> { ContentRepositoryImpl(get()) }
    single<BackupRepository> { BackupRepositoryImpl(get(), get(), FileSystem.SYSTEM, get<String>(filesDirQualifier).toPath()) }
    single<ReminderSettingsRepository> { ReminderSettingsRepositoryImpl(get()) }
    single<AppShellSettingsRepository> { AppShellSettingsRepositoryImpl(get()) }
    single<MeditationSettingsRepository> { MeditationSettingsRepositoryImpl(get()) }
    single<MindfulnessSettingsRepository> { MindfulnessSettingsRepositoryImpl(get()) }
    single<PracticeSettingsRepository> { PracticeSettingsRepositoryImpl(get()) }
    single<WidgetSettingsRepository> { WidgetSettingsRepositoryImpl(get()) }
    single<ReaderSettingsRepository> { ReaderSettingsRepositoryImpl(get()) }
    single<DevoteeSettingsRepository> { DevoteeSettingsRepositoryImpl(get()) }
    single<DisplaySettingsRepository> { DisplaySettingsRepositoryImpl(get()) }
}
