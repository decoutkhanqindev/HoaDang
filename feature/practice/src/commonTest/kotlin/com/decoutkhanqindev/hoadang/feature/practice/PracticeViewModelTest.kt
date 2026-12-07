package com.decoutkhanqindev.hoadang.feature.practice

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveInProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.MalaProgressUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.PracticeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private class NoReading : ReadingStateRepository {
        override fun observeInProgress(): Flow<ReadingState?> = flowOf(null)

        override fun observe(contentType: com.decoutkhanqindev.hoadang.core.domain.model.ContentType, contentId: String): Flow<ReadingState?> = flowOf(null)

        override suspend fun savePosition(contentType: com.decoutkhanqindev.hoadang.core.domain.model.ContentType, contentId: String, partIndex: Int, offset: Int) = Unit

        override suspend fun toggleFavorite(contentType: com.decoutkhanqindev.hoadang.core.domain.model.ContentType, contentId: String) = Unit
    }

    private class Sutras : SutraRepository {
        override suspend fun categories(): List<ContentCategory> = listOf(ContentCategory("a", "A", 9, ""), ContentCategory("b", "B", 5, ""))

        override suspend fun byCategory(categoryId: String): List<Sutra> = emptyList()

        override suspend fun search(foldedQuery: String): List<Sutra> = emptyList()

        override suspend fun get(id: String): Sutra? = null

        override fun observeFavorites(): Flow<List<Sutra>> = flowOf(emptyList())
    }

    private class Mindfulness : MindfulnessSettingsRepository {
        private val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_small",
            skipUntil = null,
        )

        override suspend fun mindfulnessSettings(): MindfulnessSettings = settings

        override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = flowOf(settings)

        override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) = Unit

        override suspend fun skipMindfulnessUntil(date: LocalDate) = Unit
    }

    @Test
    fun `the practice tab shows the paused mala today counts sutras and the mindfulness bell`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val settings = FakePracticeSettingsRepository(
                defaultPracticeSettings(
                    strikes = StrikeCount(LocalDate(2026, 12, 8), 54, 12480),
                    malaProgress = MalaProgress(bead = 42, round = 2, isInProgress = true),
                ),
            )
            val viewModel = PracticeViewModel(
                observePracticeSettingsUseCase = ObservePracticeSettingsUseCase(settings),
                observeTodayPracticeUseCase = ObserveTodayPracticeUseCase(FakePracticeRepository(PracticeStats(54, 258, 2, 10, 0))),
                observeInProgressUseCase = ObserveInProgressUseCase(NoReading(), Sutras()),
                observeMindfulnessSettingsUseCase = ObserveMindfulnessSettingsUseCase(Mindfulness()),
                getSutraCategoriesUseCase = GetSutraCategoriesUseCase(Sutras()),
                clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            runCurrent()
            val state = viewModel.state.value

            assertEquals(MalaProgressUiModel(bead = 42, beadsPerRound = 108, round = 2), state.malaInProgress)
            assertEquals(54, state.todayStrikes)
            assertEquals(258, state.todayBeads)
            assertEquals(14, state.sutraCount)
            assertEquals(30, state.mindfulness.intervalMinutes)
            assertEquals("07:00", state.mindfulness.windowStart)
            viewModel.viewModelScope.cancel()
            runCurrent()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `yesterday strikes do not count today`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val settings = FakePracticeSettingsRepository(defaultPracticeSettings(strikes = StrikeCount(LocalDate(2026, 12, 7), 54, 12480)))
            val viewModel = PracticeViewModel(
                observePracticeSettingsUseCase = ObservePracticeSettingsUseCase(settings),
                observeTodayPracticeUseCase = ObserveTodayPracticeUseCase(FakePracticeRepository()),
                observeInProgressUseCase = ObserveInProgressUseCase(NoReading(), Sutras()),
                observeMindfulnessSettingsUseCase = ObserveMindfulnessSettingsUseCase(Mindfulness()),
                getSutraCategoriesUseCase = GetSutraCategoriesUseCase(Sutras()),
                clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            runCurrent()

            assertEquals(0, viewModel.state.value.todayStrikes)
            assertEquals(null, viewModel.state.value.malaInProgress)
            viewModel.viewModelScope.cancel()
            runCurrent()
        } finally {
            Dispatchers.resetMain()
        }
    }
}
