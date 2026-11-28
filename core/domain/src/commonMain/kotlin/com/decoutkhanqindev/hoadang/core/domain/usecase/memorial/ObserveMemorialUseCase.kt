package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.anniversary.nextAnniversary
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class ObserveMemorialUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val contentRepository: ContentRepository,
) {
    operator fun invoke(deceasedId: Long, today: LocalDate): Flow<Anniversary?> {
        return deceasedRepository.observeAll().map { deceasedList ->
            val deceased = deceasedList.find { it.id == deceasedId } ?: return@map null
            val rules = contentRepository.anniversaryRules()
            nextAnniversary(deceased, today, rules)
        }
    }
}
