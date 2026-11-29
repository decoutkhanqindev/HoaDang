package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class PersonalEventBackupDto(
    val id: Long,
    val title: String,
    val calendarType: String,
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean = false,
    val isYearly: Boolean,
    val remindDaysBefore: Int,
    val remindMinuteOfDay: Int,
    val createdAtMillis: Long,
)
