package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import kotlin.time.Instant

internal fun PracticeSessionEntity.toDomain(): PracticeSession? {
    val practiceType = type.toEnumOrNull<PracticeType>() ?: return null
    return PracticeSession(
        id = id,
        type = practiceType,
        startedAt = Instant.fromEpochMilliseconds(startedAtMillis),
        durationSeconds = durationSeconds,
        count = count,
    )
}

internal fun PracticeSession.toEntity(): PracticeSessionEntity = PracticeSessionEntity(
    id = id,
    type = type.toStoredId(),
    startedAtMillis = startedAt.toEpochMilliseconds(),
    durationSeconds = durationSeconds,
    count = count,
)
