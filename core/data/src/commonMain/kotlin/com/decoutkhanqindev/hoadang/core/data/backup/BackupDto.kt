package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
internal data class BackupDto(
    val schemaVersion: Int,
    val exportedAt: LocalDate,
    val appVersion: String = "",
    val deceased: List<DeceasedBackupDto> = emptyList(),
    val personalEvents: List<PersonalEventBackupDto> = emptyList(),
    val offeringChecks: List<OfferingCheckBackupDto> = emptyList(),
    val readingStates: List<ReadingStateBackupDto> = emptyList(),
    val practiceSessions: List<PracticeSessionBackupDto> = emptyList(),
    val customOfferings: List<CustomOfferingBackupDto> = emptyList(),
    val prefs: PrefsBackupDto = PrefsBackupDto(),
)
