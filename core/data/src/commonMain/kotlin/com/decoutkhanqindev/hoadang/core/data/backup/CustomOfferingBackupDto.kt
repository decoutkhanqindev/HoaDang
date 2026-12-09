package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class CustomOfferingBackupDto(
    val id: Long,
    val occasionKey: String,
    val text: String,
    val createdAtMillis: Long,
)
