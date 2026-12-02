package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface ContentRepository {
    suspend fun info(): ContentInfo

    fun observeInfo(): Flow<ContentInfo>

    suspend fun checkForUpdate(): Boolean

    suspend fun holidays(year: Int): List<Holiday>

    suspend fun quote(date: LocalDate): DailyQuote?

    suspend fun anniversaryRules(): AnniversaryRules

    suspend fun almanacRules(): AlmanacRules

    suspend fun phrases(): List<ChantPhrase>
}
