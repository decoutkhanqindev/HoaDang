package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DeletedDeceased
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class RestoreDeceasedUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val occasionRepository: OccasionRepository,
    private val portraitStorage: PortraitStorage,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(deleted: DeletedDeceased): Result<Unit> = suspendRunCatching {
        val photoPath = deleted.trashPhotoPath
            ?.let { portraitStorage.restoreFromTrash(it) }
            ?: deleted.deceased.photoPath.takeIf { deleted.trashPhotoPath == null }
        val deceasedToRestore = deleted.deceased.copy(photoPath = photoPath)
        deceasedRepository.restore(deceasedToRestore)
        occasionRepository.restoreOfferingChecks(deleted.offeringChecks)
        occasionRepository.restoreCustomOfferings(deleted.customOfferings)
        reminderScheduler.reschedule()
        widgetUpdater.refresh()
    }
}
