package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toEntity
import com.decoutkhanqindev.hoadang.core.database.dao.CustomOfferingDao
import com.decoutkhanqindev.hoadang.core.database.dao.OfferingCheckDao
import com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity
import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlin.time.Clock

internal class OccasionRepositoryImpl(
    private val contentPackLoader: ContentPackLoader,
    private val offeringCheckDao: OfferingCheckDao,
    private val customOfferingDao: CustomOfferingDao,
    private val clock: Clock = Clock.System,
) : OccasionRepository, Tag {
    private val mutex = Mutex()

    override suspend fun occasions(): List<Occasion> = readPack(contentPackLoader, emptyList()) { pack ->
        pack.occasions.mapNotNull { dto ->
            dto.toDomain() ?: null.also { log(tag).w { "Occasion ${dto.id} has an unknown date rule, skipped" } }
        }
    }

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> =
        offeringCheckDao.observeCheckedIndices(key, instanceDate.toString())
            .map { it.toSet() }
            .orFallback(this, emptySet())

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) = logOnFailure {
        val date = instanceDate.toString()
        mutex.withLock {
            if (offeringCheckDao.get(key, date, index) != null) {
                offeringCheckDao.delete(key, date, index)
            } else {
                offeringCheckDao.insert(OfferingCheckEntity(key, date, index, clock.now().toEpochMilliseconds()))
            }
        }
    }

    override suspend fun offeringChecksOf(key: String): List<OfferingCheck> =
        logOnFailure { offeringCheckDao.getByOccasion(key).map { it.toDomain() } }

    override suspend fun deleteOfferingChecks(key: String) = logOnFailure { offeringCheckDao.deleteByOccasion(key) }

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) =
        logOnFailure { offeringCheckDao.deleteBefore(date.toString()) }

    override suspend fun restoreOfferingChecks(checks: List<OfferingCheck>) =
        logOnFailure { offeringCheckDao.insertAll(checks.map { it.toEntity() }) }

    override fun customOfferings(key: String): Flow<List<CustomOffering>> =
        customOfferingDao.observe(key)
            .map { entities -> entities.map { it.toDomain() } }
            .orFallback(this, emptyList())

    override suspend fun addCustomOffering(key: String, text: String) = logOnFailure {
        val entity = CustomOfferingEntity(
            id = 0,
            occasionKey = key,
            text = text,
            createdAtMillis = clock.now().toEpochMilliseconds()
        )
        customOfferingDao.insert(entity)
        Unit
    }

    override suspend fun removeCustomOffering(key: String, id: Long) = logOnFailure {
        offeringCheckDao.deleteByItemIndex(key, -id.toInt())
        customOfferingDao.delete(id)
    }

    override suspend fun customOfferingsOf(key: String): List<CustomOffering> =
        logOnFailure { customOfferingDao.getByKey(key).map { it.toDomain() } }

    override suspend fun deleteCustomOfferings(key: String) = logOnFailure { customOfferingDao.deleteByKey(key) }

    override suspend fun restoreCustomOfferings(offerings: List<CustomOffering>) = logOnFailure {
        val createdAtMillis = clock.now().toEpochMilliseconds()
        customOfferingDao.insertAll(offerings.map { it.toEntity(createdAtMillis) })
    }
}
