package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalDate

class FakeContentRepository(
    private val holidaysByYear: Map<Int, List<Holiday>> = emptyMap(),
    private val quotesByDate: Map<LocalDate, DailyQuote> = emptyMap(),
    private val anniversaryRulesValue: AnniversaryRules = SampleData.anniversaryRules,
    private val almanacRulesValue: AlmanacRules = AlmanacRules(0, emptyMap()),
    private val isUpdateAvailable: Boolean = false,
) : ContentRepository {
    override suspend fun phrases(): List<ChantPhrase> = emptyList()

    private val _info = MutableStateFlow(
        ContentInfo(
            packVersion = 1,
            contentVersion = "1.0",
            updatedAt = LocalDate(2026, 1, 1),
            holidaysUpdatedAt = LocalDate(2026, 1, 1),
            holidayYears = holidaysByYear.keys.toList(),
        ),
    )

    override suspend fun info(): ContentInfo = _info.value

    override fun observeInfo(): Flow<ContentInfo> = _info.asStateFlow()

    override suspend fun checkForUpdate(): Boolean = isUpdateAvailable

    override suspend fun holidays(year: Int): List<Holiday> = holidaysByYear[year] ?: emptyList()

    override suspend fun quote(date: LocalDate): DailyQuote? = quotesByDate[date]

    override suspend fun anniversaryRules(): AnniversaryRules = anniversaryRulesValue

    override suspend fun almanacRules(): AlmanacRules = almanacRulesValue
}
