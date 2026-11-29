package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toEntity
import com.decoutkhanqindev.hoadang.core.database.dao.PracticeSessionDao
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus

internal class PracticeRepositoryImpl(
    private val practiceSessionDao: PracticeSessionDao,
    private val dataStoreManager: DataStoreManager,
) : PracticeRepository, Tag {
    override suspend fun record(session: PracticeSession) = logOnFailure {
        practiceSessionDao.insert(session.toEntity())
        Unit
    }

    override fun observeToday(today: LocalDate): Flow<PracticeStats> {
        val zone = TimeZone.currentSystemDefault()
        val fromMillis = today.atStartOfDayIn(zone).toEpochMilliseconds()
        val toMillis = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
        return combine(
            practiceSessionDao.observeBetween(fromMillis, toMillis),
            dataStoreManager.practice.filterNotNull(),
        ) { entities, prefs ->
            practiceStats(entities.mapNotNull { it.toDomain() }, prefs.beadsPerRound)
        }.orFallback(this, practiceStats(emptyList(), beadsPerRound = 0))
    }
}

internal fun practiceStats(sessions: List<PracticeSession>, beadsPerRound: Int): PracticeStats {
    fun List<PracticeSession>.countOf(vararg types: PracticeType) = filter { it.type in types }.sumOf { it.count }
    fun List<PracticeSession>.minutesOf(type: PracticeType) = filter { it.type == type }.sumOf { it.durationSeconds } / 60
    val beadCount = sessions.countOf(PracticeType.MALA)
    return PracticeStats(
        strikeCount = sessions.countOf(PracticeType.MO, PracticeType.BELL, PracticeType.KHANH),
        beadCount = beadCount,
        roundCount = if (beadsPerRound > 0) beadCount / beadsPerRound else 0,
        malaMinutes = sessions.minutesOf(PracticeType.MALA),
        meditationMinutes = sessions.minutesOf(PracticeType.MEDITATION),
    )
}
