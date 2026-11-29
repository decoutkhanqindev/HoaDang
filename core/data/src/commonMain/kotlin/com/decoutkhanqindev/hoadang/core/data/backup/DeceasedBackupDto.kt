package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class DeceasedBackupDto(
    val id: Long,
    val fullName: String,
    val relation: String,
    val customRelation: String? = null,
    val deathDay: Int,
    val deathMonth: Int,
    val deathYear: Int,
    val isDeathLeap: Boolean = false,
    val photoPath: String? = null,
    val note: String? = null,
    val remindDaysBefore: Int,
    val remindMinuteOfDay: Int,
    val isEveningBeforeEnabled: Boolean,
    val eveningMinuteOfDay: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
)
