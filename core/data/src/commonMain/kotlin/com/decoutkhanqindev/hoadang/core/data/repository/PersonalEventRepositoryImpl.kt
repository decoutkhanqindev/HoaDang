package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toEntity
import com.decoutkhanqindev.hoadang.core.database.dao.PersonalEventDao
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class PersonalEventRepositoryImpl(
    private val personalEventDao: PersonalEventDao,
    private val clock: Clock = Clock.System,
) : PersonalEventRepository, Tag {
    override fun observeAll(): Flow<List<PersonalEvent>> =
        personalEventDao.observeAll()
            .map { entities -> entities.map { it.toDomain() } }
            .orFallback(this, emptyList())

    override suspend fun get(id: Long): PersonalEvent? = logOnFailure { personalEventDao.get(id)?.toDomain() }

    override suspend fun save(event: PersonalEvent): Long = logOnFailure {
        val existing = if (event.id == 0L) null else personalEventDao.get(event.id)
        if (existing == null) {
            personalEventDao.insert(event.toEntity(createdAtMillis = clock.now().toEpochMilliseconds()))
        } else {
            personalEventDao.update(event.toEntity(createdAtMillis = existing.createdAtMillis))
            event.id
        }
    }

    override suspend fun delete(id: Long) = logOnFailure { personalEventDao.delete(id) }

    override suspend fun restore(event: PersonalEvent) = logOnFailure {
        personalEventDao.insert(event.toEntity(createdAtMillis = clock.now().toEpochMilliseconds()))
        Unit
    }
}
