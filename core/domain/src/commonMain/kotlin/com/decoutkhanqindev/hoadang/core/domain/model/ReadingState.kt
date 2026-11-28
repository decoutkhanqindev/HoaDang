package com.decoutkhanqindev.hoadang.core.domain.model

import kotlin.time.Instant

data class ReadingState(
    val contentType: ContentType,
    val contentId: String,
    val partIndex: Int,
    val offset: Int,
    val isFavorite: Boolean,
    val lastOpenedAt: Instant?,
)
