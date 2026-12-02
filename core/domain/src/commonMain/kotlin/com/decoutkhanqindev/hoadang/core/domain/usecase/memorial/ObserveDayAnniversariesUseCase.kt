package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.anniversary.anniversaryOn
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class ObserveDayAnniversariesUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val contentRepository: ContentRepository,
) {
    operator fun invoke(date: LocalDate, today: LocalDate): Flow<List<Anniversary>> =
        deceasedRepository.observeAll().map { deceasedList ->
            val rules = contentRepository.anniversaryRules()
            deceasedList.mapNotNull { anniversaryOn(it, date, today, rules) }.sortedBy { it.deceased.id }
        }
}
