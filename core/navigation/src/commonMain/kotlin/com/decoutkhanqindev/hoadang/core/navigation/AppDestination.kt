package com.decoutkhanqindev.hoadang.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination : NavKey {
    @Serializable
    data object SplashDestination : AppDestination

    @Serializable
    data object OnboardingDestination : AppDestination

    @Serializable
    data object WelcomeStepDestination : AppDestination

    @Serializable
    data object TextSizeStepDestination : AppDestination

    @Serializable
    data object InterestsStepDestination : AppDestination

    @Serializable
    data object RemindersStepDestination : AppDestination

    @Serializable
    data object WidgetStepDestination : AppDestination

    @Serializable
    data class MainDestination(val initialTab: String = "TODAY") : AppDestination

    @Serializable
    data class DayDetailDestination(val dateIso: String) : AppDestination

    @Serializable
    data class DateConverterDestination(val direction: String = "solar") : AppDestination

    @Serializable
    data object HolidaysDestination : AppDestination

    @Serializable
    data class DeceasedFormDestination(
        val deceasedId: Long? = null,
        val lunarDay: Int? = null,
        val lunarMonth: Int? = null,
        val lunarYear: Int? = null,
        val isLeapMonth: Boolean = false
    ) : AppDestination

    @Serializable
    data class MemorialDestination(val deceasedId: Long) : AppDestination

    @Serializable
    data class EventFormDestination(
        val eventId: Long? = null,
        val dateIso: String? = null
    ) : AppDestination

    @Serializable
    data class PortraitCropDestination(
        val sourcePath: String,
        val deceasedId: Long? = null
    ) : AppDestination

    @Serializable
    data class FestivalDestination(val occasionId: String) : AppDestination

    @Serializable
    data object PrayerSearchDestination : AppDestination

    @Serializable
    data class PrayerCategoryDestination(val categoryId: String) : AppDestination

    @Serializable
    data class PrayerDestination(
        val prayerId: String,
        val dateIso: String? = null,
        val deceasedId: Long? = null,
        val source: String = "category"
    ) : AppDestination

    @Serializable
    data class ReaderDestination(
        val contentType: String,
        val contentId: String
    ) : AppDestination

    @Serializable
    data object InstrumentDestination : AppDestination

    @Serializable
    data object MalaDestination : AppDestination

    @Serializable
    data object SutrasDestination : AppDestination

    @Serializable
    data class SutraListDestination(val categoryId: String) : AppDestination

    @Serializable
    data class SutraDestination(val sutraId: String) : AppDestination

    @Serializable
    data object SutraSearchDestination : AppDestination

    @Serializable
    data object MeditationSetupDestination : AppDestination

    @Serializable
    data object MeditationPrepareDestination : AppDestination

    @Serializable
    data object MeditationDestination : AppDestination

    @Serializable
    data class MeditationDoneDestination(val actualMinutes: Int) : AppDestination

    @Serializable
    data object MindfulnessBellDestination : AppDestination

    @Serializable
    data object ExactAlarmDestination : AppDestination

    @Serializable
    data object SettingsDestination : AppDestination

    @Serializable
    data object DisplaySettingsDestination : AppDestination

    @Serializable
    data object NotificationSettingsDestination : AppDestination

    @Serializable
    data object FestivalRemindersDestination : AppDestination

    @Serializable
    data object DevoteeInfoDestination : AppDestination

    @Serializable
    data object BackupDestination : AppDestination

    @Serializable
    data object ContentInfoDestination : AppDestination

    @Serializable
    data object AboutDestination : AppDestination

    @Serializable
    data object WidgetSettingsDestination : AppDestination

    @Serializable
    data object TodayDestination : AppDestination

    @Serializable
    data object CalendarDestination : AppDestination

    @Serializable
    data object MemorialsDestination : AppDestination

    @Serializable
    data object FestivalsDestination : AppDestination

    @Serializable
    data object PrayersDestination : AppDestination

    @Serializable
    data object PracticeDestination : AppDestination
}
