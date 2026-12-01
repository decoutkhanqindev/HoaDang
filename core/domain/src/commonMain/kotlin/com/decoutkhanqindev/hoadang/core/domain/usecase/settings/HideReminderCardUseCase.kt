package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import kotlinx.datetime.LocalDate

class HideReminderCardUseCase(
    private val appShellSettingsRepository: AppShellSettingsRepository,
) {
    suspend operator fun invoke(until: LocalDate): Result<Unit> = suspendRunCatching {
        appShellSettingsRepository.hideReminderCardUntil(until)
    }
}
