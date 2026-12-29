package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.model.SutraPart
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReaderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.GetReadableUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReadingPositionUseCase
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.datetime.LocalDate

internal class FakeReaderSettingsRepository(
    settings: ReaderSettings = ReaderSettings(),
    private val loadDelayMillis: Long = 0,
) : ReaderSettingsRepository {
    val settings = MutableStateFlow(settings)

    override fun observeReaderSettings(): Flow<ReaderSettings> = settings.onStart { delay(loadDelayMillis) }

    override suspend fun saveReaderSettings(settings: ReaderSettings) {
        this.settings.value = settings
    }
}

internal class FakeReadingStateRepository(
    val favoriteIds: MutableStateFlow<Set<String>> = MutableStateFlow(emptySet()),
) : ReadingStateRepository {
    val states = MutableStateFlow<Map<String, ReadingState>>(emptyMap())
    val saved = mutableListOf<Pair<Int, Int>>()
    var toggleShouldFail = false

    override fun observe(contentType: ContentType, contentId: String): Flow<ReadingState?> = states.map { it[contentId] }

    override suspend fun savePosition(contentType: ContentType, contentId: String, partIndex: Int, offset: Int) {
        saved += partIndex to offset
        states.value += contentId to ReadingState(contentType, contentId, partIndex, offset, isFavorite = false, lastOpenedAt = null)
    }

    override suspend fun toggleFavorite(contentType: ContentType, contentId: String) {
        if (toggleShouldFail) error("Toggle failed")
        favoriteIds.value = if (contentId in favoriteIds.value) favoriteIds.value - contentId else favoriteIds.value + contentId
    }

    override fun observeInProgress(): Flow<ReadingState?> = flowOf(null)
}

internal class FakeSutraRepository(private val sutras: List<Sutra>) : SutraRepository {
    override suspend fun categories(): List<ContentCategory> = emptyList()

    override suspend fun byCategory(categoryId: String): List<Sutra> = emptyList()

    override suspend fun search(foldedQuery: String): List<Sutra> = emptyList()

    override suspend fun get(id: String): Sutra? = sutras.firstOrNull { it.id == id }

    override fun observeFavorites(): Flow<List<Sutra>> = flowOf(emptyList())
}

internal class FixedContentRepository : ContentRepository {
    private val info = ContentInfo(
        packVersion = 1,
        contentVersion = CONTENT_VERSION,
        updatedAt = LocalDate(2026, 12, 1),
        holidaysUpdatedAt = LocalDate(2026, 12, 1),
        holidayYears = emptyList(),
    )

    override suspend fun info(): ContentInfo = info

    override fun observeInfo(): Flow<ContentInfo> = flowOf(info)

    override suspend fun checkForUpdate(): Boolean = false

    override suspend fun holidays(year: Int): List<Holiday> = emptyList()

    override suspend fun quote(date: LocalDate): DailyQuote? = null

    override suspend fun anniversaryRules(): AnniversaryRules = AnniversaryRules(
        firstYear = 2026,
        finalYear = 2026,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap(),
    )

    override suspend fun almanacRules(): AlmanacRules = error("Not used")

    override suspend fun phrases(): List<ChantPhrase> = emptyList()
}

internal const val CONTENT_VERSION = "2026.12.1"
internal const val SUTRA_ID = "kinh_a_di_da"
internal const val SUTRA_CODE = "K01"

internal val LONG_PARAGRAPH = "Nam mô A Di Đà Phật. ".repeat(12).trim()

internal val sampleSutra = Sutra(
    id = SUTRA_ID,
    code = SUTRA_CODE,
    title = "Kinh A Di Đà",
    categoryId = "tinh_do",
    minutes = 20,
    intro = "",
    parts = listOf(
        SutraPart(title = "Tán hương", text = "Đoạn một\n\n  Đoạn hai  \n", role = null),
        SutraPart(title = "Chánh kinh", text = "Đoạn ba\n$LONG_PARAGRAPH\nĐoạn năm", role = null),
        SutraPart(title = "Hồi hướng", text = "Đoạn sáu", role = null),
    ),
    translator = "",
    source = "",
    reviewedBy = "",
)

internal fun readerViewModel(
    readingStates: FakeReadingStateRepository = FakeReadingStateRepository(),
    settings: FakeReaderSettingsRepository = FakeReaderSettingsRepository(),
    sutras: List<Sutra> = listOf(sampleSutra),
    contentId: String = SUTRA_ID,
    analytics: FakeAnalytics = FakeAnalytics(),
) = ReaderViewModel(
    contentType = "sutra",
    contentId = contentId,
    getReadableUseCase = GetReadableUseCase(FakePrayerRepository(), FakeSutraRepository(sutras), FixedContentRepository()),
    observeReadingStateUseCase = ObserveReadingStateUseCase(readingStates),
    saveReadingPositionUseCase = SaveReadingPositionUseCase(readingStates),
    observeReaderSettingsUseCase = ObserveReaderSettingsUseCase(settings),
    saveReaderSettingsUseCase = SaveReaderSettingsUseCase(settings),
    analytics = analytics,
)
