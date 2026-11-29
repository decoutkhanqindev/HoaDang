package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toEntity
import com.decoutkhanqindev.hoadang.core.database.dao.DeceasedDao
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class DeceasedRepositoryImpl(
    private val deceasedDao: DeceasedDao,
    private val clock: Clock = Clock.System,
) : DeceasedRepository, Tag {
    override fun observeAll(): Flow<List<Deceased>> =
        deceasedDao.observeAll()
            .map { entities -> entities.map { it.toDomain() } }
            .orFallback(this, emptyList())

    override suspend fun get(id: Long): Deceased? = logOnFailure { deceasedDao.get(id)?.toDomain() }

    override suspend fun save(deceased: Deceased): Long = logOnFailure {
        val nowMillis = clock.now().toEpochMilliseconds()
        val existing = if (deceased.id == 0L) null else deceasedDao.get(deceased.id)
        if (existing == null) {
            deceasedDao.insert(deceased.toEntity(createdAtMillis = nowMillis, updatedAtMillis = nowMillis))
        } else {
            deceasedDao.update(deceased.toEntity(createdAtMillis = existing.createdAtMillis, updatedAtMillis = nowMillis))
            deceased.id
        }
    }

    override suspend fun delete(id: Long) = logOnFailure { deceasedDao.delete(id) }

    override suspend fun restore(deceased: Deceased) = logOnFailure {
        val nowMillis = clock.now().toEpochMilliseconds()
        deceasedDao.insert(deceased.toEntity(createdAtMillis = nowMillis, updatedAtMillis = nowMillis))
        Unit
    }
}
