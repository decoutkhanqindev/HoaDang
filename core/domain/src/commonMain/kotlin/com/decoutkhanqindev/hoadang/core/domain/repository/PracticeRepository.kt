package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface PracticeRepository {
    suspend fun record(session: PracticeSession)

    fun observeToday(today: LocalDate): Flow<PracticeStats>
}
