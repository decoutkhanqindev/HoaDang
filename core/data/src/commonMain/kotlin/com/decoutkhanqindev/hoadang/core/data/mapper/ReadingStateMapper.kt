package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import kotlin.time.Instant

internal fun ReadingStateEntity.toDomain(): ReadingState? {
    val type = contentType.toEnumOrNull<ContentType>() ?: return null
    return ReadingState(
        contentType = type,
        contentId = contentId,
        partIndex = partIndex,
        offset = charOffset,
        isFavorite = isFavorite,
        lastOpenedAt = lastOpenedAtMillis?.let(Instant::fromEpochMilliseconds),
    )
}

internal fun ReadingState.toEntity(): ReadingStateEntity = ReadingStateEntity(
    contentType = contentType.toStoredId(),
    contentId = contentId,
    partIndex = partIndex,
    charOffset = offset,
    isFavorite = isFavorite,
    lastOpenedAtMillis = lastOpenedAt?.toEpochMilliseconds(),
)
