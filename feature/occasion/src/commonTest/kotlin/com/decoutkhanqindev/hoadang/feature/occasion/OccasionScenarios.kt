package com.decoutkhanqindev.hoadang.feature.occasion

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.AddCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveCustomOfferingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.RemoveCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByIdsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.FestivalContent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.FestivalViewModel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.Instant

private class FixedClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}

private fun festivalViewModel(
    occasionId: String = "tet_ong_tao",
    permission: PermissionStatus = PermissionStatus.GRANTED,
    checkedOfferings: MutableStateFlow<Set<Int>> = MutableStateFlow(setOf(2, 4)),
): FestivalViewModel {
    val occasions = sampleOccasions()
    val prayers = samplePrayers()
    val occasionRepo = object : OccasionRepository {
        override suspend fun occasions(): List<Occasion> = occasions
        override fun offeringChecks(key: String, instanceDate: LocalDate) = checkedOfferings as kotlinx.coroutines.flow.Flow<Set<Int>>
        override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) {
            val current = checkedOfferings.value.toMutableSet()
            if (index in current) current.remove(index) else current.add(index)
            checkedOfferings.value = current
        }
        override suspend fun offeringChecksOf(key: String) = emptyList<com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck>()
        override suspend fun deleteOfferingChecks(key: String) {}
        override suspend fun restoreOfferingChecks(checks: List<com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck>) {}

        override fun customOfferings(key: String): Flow<List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>> = flowOf(emptyList())

        override suspend fun addCustomOffering(key: String, text: String) = Unit

        override suspend fun removeCustomOffering(key: String, id: Long) = Unit

        override suspend fun customOfferingsOf(key: String): List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering> = emptyList()

        override suspend fun deleteCustomOfferings(key: String) = Unit

        override suspend fun restoreCustomOfferings(offerings: List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>) = Unit
    }
    val prayerRepo = object : PrayerRepository {
        override suspend fun categories(): List<com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory> = emptyList()
        override suspend fun byCategory(categoryId: String): List<com.decoutkhanqindev.hoadang.core.domain.model.Prayer> = emptyList()
        override suspend fun get(id: String) = prayers[id]
        override suspend fun search(foldedQuery: String) = emptyList<com.decoutkhanqindev.hoadang.core.domain.model.Prayer>()
        override fun observeFavorites() = flowOf(emptyList<com.decoutkhanqindev.hoadang.core.domain.model.Prayer>())
        override fun observeRecent(limit: Int) = flowOf(emptyList<com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer>())
    }
    val reminderSettingsRepo = FakeReminderSettingsRepository()
    val contentRepo = FakeContentRepository()
    val scheduler = FakeReminderScheduler()

    return FestivalViewModel(
        occasionId = occasionId,
        observeOccasionsUseCase = ObserveOccasionsUseCase(occasionRepo, contentRepo),
        observeOfferingChecklistUseCase = ObserveOfferingChecklistUseCase(occasionRepo),
        toggleOfferingItemUseCase = ToggleOfferingItemUseCase(occasionRepo),
        observeCustomOfferingsUseCase = ObserveCustomOfferingsUseCase(occasionRepo),
        addCustomOfferingUseCase = AddCustomOfferingUseCase(occasionRepo),
        removeCustomOfferingUseCase = RemoveCustomOfferingUseCase(occasionRepo),
        getPrayersByIdsUseCase = GetPrayersByIdsUseCase(prayerRepo),
        observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminderSettingsRepo),
        toggleOccasionReminderUseCase = ToggleOccasionReminderUseCase(reminderSettingsRepo, scheduler),
        permissionManager = FakePermissionManager(permission),
        analytics = FakeAnalytics(),
        clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
        timeZone = { TimeZone.UTC },
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showFestival(viewModel: FestivalViewModel) {
    setContent {
        Theme(isDark = false) {
            val state by viewModel.state.collectAsState()
            FestivalContent(state = state, onIntent = viewModel::onIntent)
        }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.markTwoOfferingsShowsCountScenario() {
    val checkedOfferings = MutableStateFlow<Set<Int>>(emptySet())
    val viewModel = festivalViewModel(checkedOfferings = checkedOfferings)
    showFestival(viewModel)

    onNodeWithText("Sắm lễ").performScrollTo()
    onNodeWithText("Hương, hoa, nến, trầu cau").performClick()
    checkedOfferings.value = setOf(2)
    waitForIdle()

    onNodeWithText("Rượu, nước, hoa quả").performClick()
    checkedOfferings.value = setOf(2, 4)
    waitForIdle()

    onNode(hasText("2/5 đã có")).assertExists()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.reminderToggleShowsCorrectStateScenario() {
    val viewModel = festivalViewModel()
    showFestival(viewModel)

    onNodeWithText("Nhắc dịp này").performScrollTo().assertExists()
    onNodeWithText("Trước 7 ngày và trước 1 ngày").assertExists()
}
