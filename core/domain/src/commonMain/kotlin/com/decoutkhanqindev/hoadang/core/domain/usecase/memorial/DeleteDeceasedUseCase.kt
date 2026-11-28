package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DeletedDeceased
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class DeleteDeceasedUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val occasionRepository: OccasionRepository,
    private val portraitStorage: PortraitStorage,
    private val reminderScheduler: ReminderScheduler,
) {
    companion object {
        private const val KEY_PREFIX = "deceased:"
    }

    suspend operator fun invoke(id: Long): Result<DeletedDeceased> = suspendRunCatching {
        val deceased = deceasedRepository.get(id) ?: error("Deceased not found: $id")
        val key = "$KEY_PREFIX$id"
        val checks = occasionRepository.offeringChecksOf(key)
        deceasedRepository.delete(id)
        occasionRepository.deleteOfferingChecks(key)
        val trashPhotoPath = deceased.photoPath?.let { portraitStorage.moveToTrash(it) }
        reminderScheduler.reschedule()
        DeletedDeceased(deceased, checks, trashPhotoPath)
    }
}
