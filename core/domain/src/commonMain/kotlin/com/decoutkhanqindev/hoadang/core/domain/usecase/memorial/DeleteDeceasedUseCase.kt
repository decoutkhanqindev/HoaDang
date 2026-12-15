package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DeletedDeceased
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class DeleteDeceasedUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val occasionRepository: OccasionRepository,
    private val portraitStorage: PortraitStorage,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(id: Long): Result<DeletedDeceased> = suspendRunCatching {
        val deceased = deceasedRepository.get(id) ?: error("Deceased not found: $id")
        val key = Deceased.offeringKey(id)
        val checks = occasionRepository.offeringChecksOf(key)
        val customOfferings = occasionRepository.customOfferingsOf(key)
        deceasedRepository.delete(id)
        occasionRepository.deleteOfferingChecks(key)
        occasionRepository.deleteCustomOfferings(key)
        val trashPhotoPath = deceased.photoPath?.let { portraitStorage.moveToTrash(it) }
        reminderScheduler.reschedule()
        widgetUpdater.refresh()
        DeletedDeceased(deceased, checks, trashPhotoPath, customOfferings)
    }
}
