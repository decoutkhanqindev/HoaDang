package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface OccasionRepository {
    suspend fun occasions(): List<Occasion>

    fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>>

    suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int)

    suspend fun offeringChecksOf(key: String): List<OfferingCheck>

    suspend fun deleteOfferingChecks(key: String)

    suspend fun deleteOfferingChecksBefore(date: LocalDate)

    suspend fun restoreOfferingChecks(checks: List<OfferingCheck>)

    fun customOfferings(key: String): Flow<List<CustomOffering>>

    suspend fun addCustomOffering(key: String, text: String)

    suspend fun removeCustomOffering(key: String, id: Long)

    suspend fun customOfferingsOf(key: String): List<CustomOffering>

    suspend fun deleteCustomOfferings(key: String)

    suspend fun restoreCustomOfferings(offerings: List<CustomOffering>)
}
