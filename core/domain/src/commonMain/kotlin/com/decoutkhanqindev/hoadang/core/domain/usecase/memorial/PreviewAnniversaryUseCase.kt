package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.anniversary.nextAnniversary
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import kotlinx.datetime.LocalDate

class PreviewAnniversaryUseCase(
    private val contentRepository: ContentRepository,
) {
    suspend operator fun invoke(deathDate: LunarDate, today: LocalDate): Result<Anniversary?> = suspendRunCatching {
        val draft = Deceased(
            id = 0,
            fullName = "",
            relation = Relation.OTHER,
            customRelation = null,
            deathDate = deathDate,
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder(),
        )
        nextAnniversary(draft, today, contentRepository.anniversaryRules())
    }
}
