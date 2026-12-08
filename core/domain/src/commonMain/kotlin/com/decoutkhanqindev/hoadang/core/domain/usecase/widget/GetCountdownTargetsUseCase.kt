package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTarget
import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTargetKind
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.first

class GetCountdownTargetsUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(): Result<List<CountdownTarget>> = suspendRunCatching {
        val targets = mutableListOf<CountdownTarget>()
        targets.add(CountdownTarget(BuildWidgetSnapshotUseCase.AUTO, CountdownTargetKind.AUTO, null))
        val deceased = deceasedRepository.observeAll().first()
        deceased.forEach { person ->
            targets.add(
                CountdownTarget(
                    id = BuildWidgetSnapshotUseCase.DECEASED_PREFIX + person.id,
                    kind = CountdownTargetKind.DECEASED,
                    title = person.fullName,
                ),
            )
        }
        val occasions = occasionRepository.occasions()
        occasions.filter { it.rule !is OccasionDateRule.LunarMonthly }.forEach { occasion ->
            targets.add(
                CountdownTarget(
                    id = BuildWidgetSnapshotUseCase.OCCASION_PREFIX + occasion.id,
                    kind = CountdownTargetKind.OCCASION,
                    title = occasion.name,
                ),
            )
        }
        targets.add(CountdownTarget(BuildWidgetSnapshotUseCase.MOON_DAY, CountdownTargetKind.MOON_DAY, null))
        targets
    }
}
