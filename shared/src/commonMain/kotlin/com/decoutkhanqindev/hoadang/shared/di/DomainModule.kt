package com.decoutkhanqindev.hoadang.shared.di

import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ExportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ImportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ObserveBackupCountsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ReadBackupSummaryUseCase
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
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.AddCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.GetReminderOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveCustomOfferingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.PurgeOldOfferingChecksUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.RemoveCustomOfferingUseCase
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
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

internal val domainModule = module {
    factoryOf(::ExportBackupUseCase)
    factoryOf(::ImportBackupUseCase)
    factoryOf(::ReadBackupSummaryUseCase)
    factoryOf(::ObserveBackupCountsUseCase)
    factoryOf(::RecordBackupExportUseCase)
    factoryOf(::ConvertLunarToSolarUseCase)
    factoryOf(::ConvertSolarToLunarUseCase)
    factoryOf(::GetCalendarDayUseCase)
    factoryOf(::GetHolidaysUseCase)
    factoryOf(::GetLunarMonthGridUseCase)
    factoryOf(::ObserveDayItemsUseCase)
    factoryOf(::ObserveMonthGridUseCase)
    factoryOf(::ObserveUpcomingUseCase)
    factoryOf(::CheckContentUpdateUseCase)
    factoryOf(::GetContentInfoUseCase)
    factoryOf(::DeleteDeceasedUseCase)
    factoryOf(::DeletePersonalEventUseCase)
    factoryOf(::GetDeceasedUseCase)
    factoryOf(::GetPersonalEventUseCase)
    factoryOf(::ObserveAnniversariesUseCase)
    factoryOf(::ObserveDayAnniversariesUseCase)
    factoryOf(::ObserveMemorialUseCase)
    factoryOf(::GetAnniversaryPrayerUseCase)
    factoryOf(::PreviewAnniversaryUseCase)
    factoryOf(::ObservePersonalEventsUseCase)
    factoryOf(::RestoreDeceasedUseCase)
    factoryOf(::RestorePersonalEventUseCase)
    factoryOf(::SaveDeceasedUseCase)
    factoryOf(::SavePersonalEventUseCase)
    factoryOf(::ObserveOccasionsUseCase)
    factoryOf(::GetReminderOccasionsUseCase)
    factoryOf(::ObserveOfferingChecklistUseCase)
    factoryOf(::ToggleOfferingItemUseCase)
    factoryOf(::ObserveCustomOfferingsUseCase)
    factoryOf(::AddCustomOfferingUseCase)
    factoryOf(::RemoveCustomOfferingUseCase)
    factoryOf(::ObserveInProgressUseCase)
    factoryOf(::ObserveTodayPracticeUseCase)
    factoryOf(::RecordPracticeSessionUseCase)
    factoryOf(::ObservePracticeSettingsUseCase)
    factoryOf(::GetChantPhrasesUseCase)
    factoryOf(::SaveInstrumentSettingsUseCase)
    factoryOf(::SaveStrikeCountUseCase)
    factoryOf(::SaveMalaSettingsUseCase)
    factoryOf(::SaveMalaProgressUseCase)
    factoryOf(::ObserveMindfulnessSettingsUseCase)
    factoryOf(::SaveMindfulnessSettingsUseCase)
    factoryOf(::SaveReminderSettingsUseCase)
    factoryOf(::RescheduleRemindersUseCase)
    factoryOf(::ObserveMeditationSettingsUseCase)
    factoryOf(::SaveMeditationSettingsUseCase)
    factoryOf(::GetActiveMeditationUseCase)
    factoryOf(::SaveActiveMeditationUseCase)
    factoryOf(::FinishMeditationUseCase)
    factoryOf(::GetMoonDayPrayerUseCase)
    factoryOf(::GetPrayerCategoriesUseCase)
    factoryOf(::GetPrayerUseCase)
    factoryOf(::GetPrayersByIdsUseCase)
    factoryOf(::GetPrayersByCategoryUseCase)
    factoryOf(::ObservePrayerFavoritesUseCase)
    factoryOf(::ObserveRecentPrayersUseCase)
    factoryOf(::SearchPrayersUseCase)
    factoryOf(::GetReadableUseCase)
    factoryOf(::ObserveReadingStateUseCase)
    factoryOf(::SaveReadingPositionUseCase)
    factoryOf(::ToggleFavoriteUseCase)
    factoryOf(::ObserveReaderSettingsUseCase)
    factoryOf(::SaveReaderSettingsUseCase)
    factoryOf(::ObserveReminderSettingsUseCase)
    factoryOf(::PlanBellsUseCase)
    factoryOf(::SkipMindfulnessBellsUseCase)
    factoryOf(::PurgeOldOfferingChecksUseCase)
    factoryOf(::ToggleOccasionReminderUseCase)
    factoryOf(::PlanRemindersUseCase)
    factoryOf(::CompleteOnboardingUseCase)
    factoryOf(::HideReminderCardUseCase)
    factoryOf(::ObserveAppShellSettingsUseCase)
    factoryOf(::ObserveDevoteeInfoUseCase)
    factoryOf(::ObserveLaunchStateUseCase)
    factoryOf(::ObserveDisplaySettingsUseCase)
    factoryOf(::SaveDisplaySettingsUseCase)
    factoryOf(::ToggleAnalyticsUseCase)
    factoryOf(::SaveDevoteeInfoUseCase)
    factoryOf(::GetDevoteeLineUseCase)
    factoryOf(::GetSutraCategoriesUseCase)
    factoryOf(::GetSutraUseCase)
    factoryOf(::GetSutrasByCategoryUseCase)
    factoryOf(::ObserveSutraFavoritesUseCase)
    factoryOf(::SearchSutrasUseCase)
    factoryOf(::BuildWidgetSnapshotUseCase)
    factoryOf(::ObserveWidgetSettingsUseCase)
    factoryOf(::SaveWidgetSettingsUseCase)
    factoryOf(::GetCountdownTargetsUseCase)
}
