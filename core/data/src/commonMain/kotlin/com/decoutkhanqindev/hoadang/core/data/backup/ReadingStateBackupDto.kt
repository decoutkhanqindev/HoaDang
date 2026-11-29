package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class ReadingStateBackupDto(
    val contentType: String,
    val contentId: String,
    val partIndex: Int,
    val charOffset: Int,
    val isFavorite: Boolean,
    val lastOpenedAtMillis: Long? = null,
)
