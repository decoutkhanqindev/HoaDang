package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity
import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering

internal fun CustomOfferingEntity.toDomain(): CustomOffering = CustomOffering(
    id = id,
    key = occasionKey,
    text = text,
)
