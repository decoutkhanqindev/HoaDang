package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

class FakeOccasionRepository(
    private val occasions: List<Occasion> = emptyList()
) : OccasionRepository {
    private val _offeringChecks = MutableStateFlow<Map<Pair<String, LocalDate>, Set<Int>>>(emptyMap())
    private val _customOfferings = MutableStateFlow<Map<String, List<CustomOffering>>>(emptyMap())
    private var nextCustomOfferingId = 1L

    override suspend fun occasions(): List<Occasion> = occasions

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> =
        _offeringChecks.map { it[Pair(key, instanceDate)] ?: emptySet() }

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) {
        val current = _offeringChecks.value.toMutableMap()
        val k = Pair(key, instanceDate)
        val set = current[k]?.toMutableSet() ?: mutableSetOf()
        if (index in set) {
            set.remove(index)
        } else {
            set.add(index)
        }
        current[k] = set
        _offeringChecks.value = current
    }

    override suspend fun offeringChecksOf(key: String): List<OfferingCheck> {
        return _offeringChecks.value.entries
            .filter { it.key.first == key }
            .flatMap { entry ->
                entry.value.map { idx ->
                    OfferingCheck(key, entry.key.second, idx, Instant.DISTANT_PAST)
                }
            }
    }

    override suspend fun deleteOfferingChecks(key: String) {
        val current = _offeringChecks.value.toMutableMap()
        current.keys.removeAll { it.first == key }
        _offeringChecks.value = current
    }

    override suspend fun restoreOfferingChecks(checks: List<OfferingCheck>) {
        val current = _offeringChecks.value.toMutableMap()
        for (check in checks) {
            val k = Pair(check.key, check.instanceDate)
            val set = current[k]?.toMutableSet() ?: mutableSetOf()
            set.add(check.itemIndex)
            current[k] = set
        }
        _offeringChecks.value = current
    }

    override fun customOfferings(key: String): Flow<List<CustomOffering>> =
        _customOfferings.map { it[key] ?: emptyList() }

    override suspend fun addCustomOffering(key: String, text: String) {
        val current = _customOfferings.value.toMutableMap()
        val list = current[key]?.toMutableList() ?: mutableListOf()
        val id = nextCustomOfferingId++
        list.add(CustomOffering(id, key, text))
        current[key] = list
        _customOfferings.value = current
    }

    override suspend fun removeCustomOffering(key: String, id: Long) {
        val current = _customOfferings.value.toMutableMap()
        val list = current[key]?.filter { it.id != id }
        current[key] = list ?: emptyList()
        _customOfferings.value = current
    }

    override suspend fun customOfferingsOf(key: String): List<CustomOffering> = _customOfferings.value[key].orEmpty()

    override suspend fun deleteCustomOfferings(key: String) {
        _customOfferings.value = _customOfferings.value - key
    }

    override suspend fun restoreCustomOfferings(offerings: List<CustomOffering>) {
        _customOfferings.value = offerings.groupBy { it.key }.entries.fold(_customOfferings.value) { acc, (key, items) ->
            acc + (key to acc[key].orEmpty() + items)
        }
    }

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) {
        _offeringChecks.value = _offeringChecks.value.filterKeys { (_, instanceDate) -> instanceDate >= date }
    }
}
