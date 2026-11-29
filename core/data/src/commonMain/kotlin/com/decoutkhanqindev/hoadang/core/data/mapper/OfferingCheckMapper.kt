package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

internal fun OfferingCheckEntity.toDomain(): OfferingCheck = OfferingCheck(
    key = occasionId,
    instanceDate = LocalDate.parse(instanceDate),
    itemIndex = itemIndex,
    checkedAt = Instant.fromEpochMilliseconds(checkedAtMillis),
)

internal fun OfferingCheck.toEntity(): OfferingCheckEntity = OfferingCheckEntity(
    occasionId = key,
    instanceDate = instanceDate.toString(),
    itemIndex = itemIndex,
    checkedAtMillis = checkedAt.toEpochMilliseconds(),
)
