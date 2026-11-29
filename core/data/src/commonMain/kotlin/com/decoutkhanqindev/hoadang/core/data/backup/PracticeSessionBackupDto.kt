package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class PracticeSessionBackupDto(
    val id: Long,
    val type: String,
    val startedAtMillis: Long,
    val durationSeconds: Int,
    val count: Int,
)
