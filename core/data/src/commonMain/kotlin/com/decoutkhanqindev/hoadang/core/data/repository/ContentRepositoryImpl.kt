package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import com.decoutkhanqindev.hoadang.core.data.mapper.toContentInfo
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate

internal class ContentRepositoryImpl(private val contentPackLoader: ContentPackLoader) : ContentRepository, Tag {
    override suspend fun info(): ContentInfo =
        logOnFailure(Dispatchers.Default) { contentPackLoader.pack().toContentInfo(contentPackLoader.hasUpdateSource) }

    override fun observeInfo(): Flow<ContentInfo> = flow { emit(info()) }

    override suspend fun checkForUpdate(): Boolean = readOrFallback(false) { contentPackLoader.checkForUpdate() }

    override suspend fun holidays(year: Int): List<Holiday> = readPack(contentPackLoader, emptyList()) { pack ->
        pack.holidays.years.firstOrNull { it.year == year }?.holidays.orEmpty().map { it.toDomain() }
    }

    override suspend fun quote(date: LocalDate): DailyQuote? = readPack(contentPackLoader, null) { pack ->
        pack.quotes.takeIf { it.isNotEmpty() }?.let { quotes -> quotes[(date.dayOfYear - 1) % quotes.size].toDomain() }
    }

    override suspend fun phrases(): List<ChantPhrase> = readPack(contentPackLoader, emptyList()) { pack ->
        pack.phrases.map { ChantPhrase(id = it.id, text = it.text, note = it.note) }
    }

    override suspend fun anniversaryRules(): AnniversaryRules =
        readPack(contentPackLoader, DEFAULT_ANNIVERSARY_RULES) { it.anniversaryRules.toDomain() }

    override suspend fun almanacRules(): AlmanacRules =
        readPack(contentPackLoader, AlmanacRules(version = 0, goodHoursByDayChi = emptyMap())) { it.almanac.toDomain() }

    companion object {
        private val DEFAULT_ANNIVERSARY_RULES = AnniversaryRules(
            firstYear = 1,
            finalYear = 2,
            leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
            missingDay30Rule = MissingDay30Rule.USE_DAY_29,
            prayerIds = emptyMap(),
        )
    }
}
