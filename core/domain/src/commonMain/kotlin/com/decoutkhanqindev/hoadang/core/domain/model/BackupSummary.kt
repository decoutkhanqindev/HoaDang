package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class BackupSummary(val exportedAt: LocalDate, val deceasedCount: Int, val eventCount: Int, val schemaVersion: Int)
