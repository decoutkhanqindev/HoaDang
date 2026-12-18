package com.decoutkhanqindev.hoadang.feature.sutra

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.model.SutraPart
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveInProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutrasByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.ObserveSutraFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.SearchSutrasUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.SutraListViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.SutrasViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.SutraSearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

internal class FakeReadingStateRepository : ReadingStateRepository {
    val states = MutableStateFlow<Map<String, ReadingState>>(emptyMap())
    var isBroken = false
    var toggleShouldFail = false

    fun put(contentId: String, partIndex: Int = 0, offset: Int = 0, isFavorite: Boolean = false) {
        states.update { it + (contentId to ReadingState(ContentType.SUTRA, contentId, partIndex, offset, isFavorite, lastOpenedAt = null)) }
    }

    override fun observe(contentType: ContentType, contentId: String): Flow<ReadingState?> = states.map { it[contentId] }

    override suspend fun savePosition(contentType: ContentType, contentId: String, partIndex: Int, offset: Int) {
        val current = states.value[contentId]
        put(contentId, partIndex, offset, current?.isFavorite == true)
    }

    override suspend fun toggleFavorite(contentType: ContentType, contentId: String) {
        if (isBroken || toggleShouldFail) error("Broken")
        val current = states.value[contentId]
        put(contentId, current?.partIndex ?: 0, current?.offset ?: 0, current?.isFavorite != true)
    }

    override fun observeInProgress(): Flow<ReadingState?> =
        states.map { all -> all.values.firstOrNull { it.partIndex > 0 || it.offset > 0 } }
}

internal class FakeSutraRepository(
    private val categories: List<ContentCategory> = listOf(KINH, CHU),
    private val sutras: List<Sutra> = sampleSutras,
    private val readingStates: FakeReadingStateRepository = FakeReadingStateRepository(),
) : SutraRepository {
    val searches = mutableListOf<String>()
    var isBroken = false

    override suspend fun categories(): List<ContentCategory> = if (isBroken) error("Broken") else categories

    override suspend fun byCategory(categoryId: String): List<Sutra> =
        if (isBroken) error("Broken") else sutras.filter { it.categoryId == categoryId }

    override suspend fun search(foldedQuery: String): List<Sutra> {
        searches += foldedQuery
        return sutras.filter { foldedQuery in it.title.foldVietnamese() }
    }

    override suspend fun get(id: String): Sutra? = if (isBroken) error("Broken") else sutras.firstOrNull { it.id == id }

    override fun observeFavorites(): Flow<List<Sutra>> =
        readingStates.states.map { all -> sutras.filter { all[it.id]?.isFavorite == true } }
}

internal class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}

internal class FixedContentRepository : ContentRepository {
    override suspend fun info(): ContentInfo = ContentInfo(
        packVersion = 1,
        contentVersion = CONTENT_VERSION,
        updatedAt = LocalDate(2026, 12, 1),
        holidaysUpdatedAt = LocalDate(2026, 12, 1),
        holidayYears = emptyList(),
    )

    override fun observeInfo(): Flow<ContentInfo> = emptyFlow()

    override suspend fun checkForUpdate(): Boolean = false

    override suspend fun holidays(year: Int): List<Holiday> = emptyList()

    override suspend fun quote(date: LocalDate): DailyQuote? = null

    override suspend fun anniversaryRules(): AnniversaryRules = error("Not used")

    override suspend fun almanacRules(): AlmanacRules = error("Not used")

    override suspend fun phrases(): List<ChantPhrase> = emptyList()
}

internal const val CONTENT_VERSION = "1.0.3"
internal const val A_DI_DA = "kinh_a_di_da"
internal const val DAI_BI = "chu_dai_bi"

internal val KINH = ContentCategory(id = "kinh", name = "Kinh nhật tụng", count = 3, iconKey = "book")
internal val CHU = ContentCategory(id = "chu", name = "Chú", count = 2, iconKey = "lotus")

internal fun sampleSutra(id: String, title: String, categoryId: String, minutes: Int, partCount: Int = 1) = Sutra(
    id = id,
    code = id,
    title = title,
    categoryId = categoryId,
    minutes = minutes,
    intro = " Giới thiệu mẫu ",
    parts = List(partCount) { SutraPart(title = "Phần mẫu ${it + 1}", text = "Đoạn mẫu", role = null) },
    translator = "Người dịch mẫu",
    source = "Gói mẫu",
    reviewedBy = "Người duyệt mẫu",
)

internal val sampleSutras = listOf(
    sampleSutra(A_DI_DA, "Kinh A Di Đà", KINH.id, minutes = 25, partCount = 7),
    sampleSutra("bat_nha_tam_kinh", "Bát Nhã Tâm Kinh", KINH.id, minutes = 3),
    sampleSutra(DAI_BI, "Chú Đại Bi", CHU.id, minutes = 6),
    sampleSutra("nghi_thuc_dai_bi", "Nghi thức trì Chú Đại Bi", KINH.id, minutes = 15),
    sampleSutra("chu_vang_sanh", "Chú Vãng Sanh", CHU.id, minutes = 3),
)

internal fun sutrasViewModel(repository: FakeSutraRepository, readingStates: FakeReadingStateRepository) = SutrasViewModel(
    getSutraCategoriesUseCase = GetSutraCategoriesUseCase(repository),
    observeSutraFavoritesUseCase = ObserveSutraFavoritesUseCase(repository),
    observeInProgressUseCase = ObserveInProgressUseCase(readingStates, repository),
)

internal fun sutraListViewModel(
    repository: FakeSutraRepository,
    readingStates: FakeReadingStateRepository,
    categoryId: String = KINH.id,
) = SutraListViewModel(
    categoryId = categoryId,
    getSutraCategoriesUseCase = GetSutraCategoriesUseCase(repository),
    getSutrasByCategoryUseCase = GetSutrasByCategoryUseCase(repository),
    observeSutraFavoritesUseCase = ObserveSutraFavoritesUseCase(repository),
    toggleFavoriteUseCase = ToggleFavoriteUseCase(readingStates),
)

internal fun sutraViewModel(
    repository: FakeSutraRepository,
    readingStates: FakeReadingStateRepository,
    sutraId: String = A_DI_DA,
) = SutraViewModel(
    sutraId = sutraId,
    getSutraUseCase = GetSutraUseCase(repository),
    getSutraCategoriesUseCase = GetSutraCategoriesUseCase(repository),
    getContentInfoUseCase = GetContentInfoUseCase(FixedContentRepository()),
    observeReadingStateUseCase = ObserveReadingStateUseCase(readingStates),
    toggleFavoriteUseCase = ToggleFavoriteUseCase(readingStates),
)

internal fun sutraSearchViewModel(repository: FakeSutraRepository, analytics: Analytics) = SutraSearchViewModel(
    searchSutrasUseCase = SearchSutrasUseCase(repository),
    getSutraCategoriesUseCase = GetSutraCategoriesUseCase(repository),
    analytics = analytics,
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
