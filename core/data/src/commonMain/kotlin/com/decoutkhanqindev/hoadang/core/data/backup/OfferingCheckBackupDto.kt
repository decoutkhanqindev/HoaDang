package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class OfferingCheckBackupDto(
    val occasionId: String,
    val instanceDate: String,
    val itemIndex: Int,
    val checkedAtMillis: Long,
)
