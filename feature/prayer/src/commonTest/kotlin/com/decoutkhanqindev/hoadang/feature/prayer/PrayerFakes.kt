package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObservePrayerFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObserveRecentPrayersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.SearchPrayersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.PrayerCategoryViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.PrayersViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.PrayerSearchViewModel
import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

internal class FakePrayerRepository(
    private val categories: List<ContentCategory> = emptyList(),
    private val prayers: List<Prayer> = emptyList(),
    val favoriteIds: MutableStateFlow<Set<String>> = MutableStateFlow(emptySet()),
    val recent: MutableStateFlow<List<RecentPrayer>> = MutableStateFlow(emptyList()),
) : PrayerRepository {
    val searches = mutableListOf<String>()
    var isBroken = false

    override suspend fun categories(): List<ContentCategory> = if (isBroken) error("Broken") else categories

    override suspend fun byCategory(categoryId: String): List<Prayer> =
        if (isBroken) error("Broken") else prayers.filter { it.categoryId == categoryId }

    override suspend fun search(foldedQuery: String): List<Prayer> {
        searches += foldedQuery
        return prayers.filter { foldedQuery in it.title.foldVietnamese() }
    }

    override suspend fun get(id: String): Prayer? = prayers.firstOrNull { it.id == id }

    override fun observeFavorites(): Flow<List<Prayer>> = favoriteIds.map { ids -> prayers.filter { it.id in ids } }

    override fun observeRecent(limit: Int): Flow<List<RecentPrayer>> = recent.map { it.take(limit) }
}

internal class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}

internal class FixedClock(private val now: Instant) : Clock {
    override fun now(): Instant = now
}

internal val MONTHLY = ContentCategory(id = "hang_thang", name = "Mùng 1 và rằm", count = 3, iconKey = "moon")
internal val ANNIVERSARY = ContentCategory(id = "gio", name = "Giỗ", count = 1, iconKey = "portrait")

internal fun samplePrayer(id: String, title: String, categoryId: String = MONTHLY.id, whenToUse: String = "Sáng mùng 1") = Prayer(
    id = id,
    code = id,
    title = title,
    categoryId = categoryId,
    minutes = 3,
    whenToUse = whenToUse,
    offerings = emptyList(),
    body = emptyList(),
    source = "",
    reviewedBy = "",
    reviewedAt = LocalDate(2026, 12, 1),
)

internal val samplePrayers = listOf(
    samplePrayer("van_khan_mung1", "Văn khấn mùng 1"),
    samplePrayer("van_khan_ram", "Văn khấn rằm", whenToUse = "Ngày rằm"),
    samplePrayer("van_khan_than_tai_ram", "Văn khấn Thần Tài ngày rằm", whenToUse = "Ngày rằm"),
    samplePrayer("van_khan_gio_thuong", "Văn khấn giỗ thường", categoryId = ANNIVERSARY.id, whenToUse = "Ngày giỗ"),
)

internal val TEST_NOW: Instant = Instant.parse("2026-12-08T03:00:00Z")

internal fun prayerRepository(
    categories: List<ContentCategory> = listOf(MONTHLY, ANNIVERSARY),
    prayers: List<Prayer> = samplePrayers,
) = FakePrayerRepository(categories = categories, prayers = prayers)

internal fun prayersViewModel(repository: FakePrayerRepository) = PrayersViewModel(
    getPrayerCategoriesUseCase = GetPrayerCategoriesUseCase(repository),
    observePrayerFavoritesUseCase = ObservePrayerFavoritesUseCase(repository),
    observeRecentPrayersUseCase = ObserveRecentPrayersUseCase(repository),
    clock = FixedClock(TEST_NOW),
    timeZone = { TimeZone.of("Asia/Ho_Chi_Minh") },
)

internal fun prayerSearchViewModel(repository: FakePrayerRepository, analytics: Analytics) = PrayerSearchViewModel(
    searchPrayersUseCase = SearchPrayersUseCase(repository),
    getPrayerCategoriesUseCase = GetPrayerCategoriesUseCase(repository),
    analytics = analytics,
)

internal fun prayerCategoryViewModel(
    repository: FakePrayerRepository,
    readingStates: FakeReadingStateRepository = FakeReadingStateRepository(repository.favoriteIds),
    categoryId: String = MONTHLY.id,
) = PrayerCategoryViewModel(
    categoryId = categoryId,
    getPrayerCategoriesUseCase = GetPrayerCategoriesUseCase(repository),
    getPrayersByCategoryUseCase = GetPrayersByCategoryUseCase(repository),
    observePrayerFavoritesUseCase = ObservePrayerFavoritesUseCase(repository),
    toggleFavoriteUseCase = ToggleFavoriteUseCase(readingStates),
)

@OptIn(ExperimentalCoroutinesApi::class)
internal fun <VM : BaseViewModel<*, *, E>, E> viewModelTest(
    create: () -> VM,
    block: suspend TestScope.(VM, List<E>) -> Unit,
) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        val viewModel = create()
        val effects = mutableListOf<E>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
        try {
            runCurrent()
            block(viewModel, effects)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    } finally {
        Dispatchers.resetMain()
    }
}
