package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.anniversary.nextAnniversary
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class ObserveAnniversariesUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val contentRepository: ContentRepository,
) {
    operator fun invoke(today: LocalDate): Flow<List<Anniversary>> {
        return deceasedRepository.observeAll().map { deceasedList ->
            val rules = contentRepository.anniversaryRules()
            deceasedList
                .mapNotNull { nextAnniversary(it, today, rules) }
                .sortedWith(compareBy<Anniversary> { it.daysLeft }.thenBy { it.deceased.id })
        }
    }
}
