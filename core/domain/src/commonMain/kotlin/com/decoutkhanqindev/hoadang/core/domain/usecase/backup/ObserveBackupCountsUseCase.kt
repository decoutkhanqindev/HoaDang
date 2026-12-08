package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.domain.model.BackupCounts
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveBackupCountsUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val personalEventRepository: PersonalEventRepository,
) {
    operator fun invoke(): Flow<BackupCounts> = combine(
        deceasedRepository.observeAll(),
        personalEventRepository.observeAll(),
    ) { deceased, events ->
        BackupCounts(deceasedCount = deceased.size, eventCount = events.size)
    }
}
