package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.WidgetSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.OnboardingViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.AboutViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.BackupViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.ContentInfoViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.DevoteeInfoViewModel
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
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
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ExportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ImportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ReadBackupSummaryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ObserveBackupCountsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.RecordBackupExportUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetHolidaysUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetLunarMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.CheckContentUpdateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeleteDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeletePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetAnniversaryPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetPersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveDayAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveMemorialUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObservePersonalEventsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.PreviewAnniversaryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestoreDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestorePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SavePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.GetReminderOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveInProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.RecordPracticeSessionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.GetChantPhrasesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveInstrumentSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveStrikeCountUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveMalaSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.SaveMalaProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.FinishMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.GetActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.ObserveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.SaveActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.SaveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.RescheduleRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetMoonDayPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByIdsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObservePrayerFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObserveRecentPrayersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.SearchPrayersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.GetReadableUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReadingPositionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SkipMindfulnessBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.CompleteOnboardingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.GetDevoteeLineUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.HideReminderCardUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveLaunchStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ToggleAnalyticsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutrasByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.ObserveSutraFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.SearchSutrasUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.GetCountdownTargetsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.ObserveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.SaveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.motion.MotionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.SplashViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.PrayersViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.PrayerSearchViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.FestivalRemindersViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.DisplaySettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.SettingsViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.SutrasViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.SutraSearchViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.TodayViewModel
import kotlin.reflect.KClass
import org.koin.core.Koin

internal val graphTypes: List<KClass<*>> = listOf(
    DataStoreManager::class,
    HapticManager::class,
    MotionManager::class,
    PermissionManager::class,
    SystemSettingsManager::class,
    ShareManager::class,
    ScreenAwakeManager::class,
    SystemBarsManager::class,
    FileTransferManager::class,
    SoundManager::class,
    BellManager::class,
    PortraitManager::class,
    WidgetManager::class,
    AppInfoManager::class,
    Analytics::class,
    AppShellSettingsRepository::class,
    BackupRepository::class,
    CalendarRepository::class,
    ContentRepository::class,
    DeceasedRepository::class,
    DevoteeSettingsRepository::class,
    MeditationSettingsRepository::class,
    MindfulnessSettingsRepository::class,
    OccasionRepository::class,
    PersonalEventRepository::class,
    PracticeRepository::class,
    PrayerRepository::class,
    ReaderSettingsRepository::class,
    ReadingStateRepository::class,
    ReminderSettingsRepository::class,
    SutraRepository::class,
    WidgetSettingsRepository::class,
    DisplaySettingsRepository::class,
    ExportBackupUseCase::class,
    ImportBackupUseCase::class,
    ReadBackupSummaryUseCase::class,
    ObserveBackupCountsUseCase::class,
    RecordBackupExportUseCase::class,
    ConvertLunarToSolarUseCase::class,
    ConvertSolarToLunarUseCase::class,
    GetCalendarDayUseCase::class,
    GetHolidaysUseCase::class,
    GetLunarMonthGridUseCase::class,
    ObserveDayItemsUseCase::class,
    ObserveMonthGridUseCase::class,
    ObserveUpcomingUseCase::class,
    CheckContentUpdateUseCase::class,
    GetContentInfoUseCase::class,
    DeleteDeceasedUseCase::class,
    DeletePersonalEventUseCase::class,
    GetAnniversaryPrayerUseCase::class,
    GetDeceasedUseCase::class,
    GetPersonalEventUseCase::class,
    ObserveAnniversariesUseCase::class,
    ObserveDayAnniversariesUseCase::class,
    ObserveMemorialUseCase::class,
    ObservePersonalEventsUseCase::class,
    PreviewAnniversaryUseCase::class,
    RestoreDeceasedUseCase::class,
    RestorePersonalEventUseCase::class,
    SaveDeceasedUseCase::class,
    SavePersonalEventUseCase::class,
    ObserveOccasionsUseCase::class,
    GetReminderOccasionsUseCase::class,
    ObserveOfferingChecklistUseCase::class,
    ToggleOfferingItemUseCase::class,
    ObserveInProgressUseCase::class,
    ObserveTodayPracticeUseCase::class,
    RecordPracticeSessionUseCase::class,
    ObservePracticeSettingsUseCase::class,
    GetChantPhrasesUseCase::class,
    SaveInstrumentSettingsUseCase::class,
    SaveStrikeCountUseCase::class,
    SaveMalaSettingsUseCase::class,
    SaveMalaProgressUseCase::class,
    ObserveMindfulnessSettingsUseCase::class,
    SaveMindfulnessSettingsUseCase::class,
    SaveReminderSettingsUseCase::class,
    RescheduleRemindersUseCase::class,
    ObserveMeditationSettingsUseCase::class,
    SaveMeditationSettingsUseCase::class,
    GetActiveMeditationUseCase::class,
    SaveActiveMeditationUseCase::class,
    FinishMeditationUseCase::class,
    GetMoonDayPrayerUseCase::class,
    GetPrayerCategoriesUseCase::class,
    GetPrayerUseCase::class,
    GetPrayersByIdsUseCase::class,
    GetPrayersByCategoryUseCase::class,
    ObservePrayerFavoritesUseCase::class,
    ObserveRecentPrayersUseCase::class,
    SearchPrayersUseCase::class,
    GetReadableUseCase::class,
    ObserveReadingStateUseCase::class,
    SaveReadingPositionUseCase::class,
    ToggleFavoriteUseCase::class,
    ObserveReaderSettingsUseCase::class,
    SaveReaderSettingsUseCase::class,
    ObserveReminderSettingsUseCase::class,
    PlanBellsUseCase::class,
    SkipMindfulnessBellsUseCase::class,
    ToggleOccasionReminderUseCase::class,
    PlanRemindersUseCase::class,
    CompleteOnboardingUseCase::class,
    HideReminderCardUseCase::class,
    ObserveAppShellSettingsUseCase::class,
    ObserveDevoteeInfoUseCase::class,
    ObserveDisplaySettingsUseCase::class,
    ObserveLaunchStateUseCase::class,
    SaveDisplaySettingsUseCase::class,
    ToggleAnalyticsUseCase::class,
    SaveDevoteeInfoUseCase::class,
    GetDevoteeLineUseCase::class,
    GetSutraCategoriesUseCase::class,
    GetSutraUseCase::class,
    GetSutrasByCategoryUseCase::class,
    ObserveSutraFavoritesUseCase::class,
    SearchSutrasUseCase::class,
    BuildWidgetSnapshotUseCase::class,
    ObserveWidgetSettingsUseCase::class,
    SaveWidgetSettingsUseCase::class,
    GetCountdownTargetsUseCase::class,
    SplashViewModel::class,
    OnboardingViewModel::class,
    DevoteeInfoViewModel::class,
    BackupViewModel::class,
    ContentInfoViewModel::class,
    AboutViewModel::class,
    WidgetSettingsViewModel::class,
    TodayViewModel::class,
    PrayersViewModel::class,
    PrayerSearchViewModel::class,
    SutrasViewModel::class,
    SutraSearchViewModel::class,
    SettingsViewModel::class,
    DisplaySettingsViewModel::class,
    NotificationSettingsViewModel::class,
    FestivalRemindersViewModel::class,
)

internal fun Koin.unresolved(types: List<KClass<*>>): Set<KClass<*>> =
    types.filterTo(mutableSetOf()) { type -> runCatching { get<Any>(type) }.isFailure }
