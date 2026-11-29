package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.content.dto.SutraContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.SutraPartContentDto
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.model.SutraPart
import com.decoutkhanqindev.hoadang.core.domain.model.SutraPartRole

internal fun SutraContentDto.toDomain(): Sutra = Sutra(
    id = id,
    code = code,
    title = title,
    categoryId = categoryId,
    minutes = minutes,
    intro = intro,
    parts = parts.map { it.toDomain() },
    translator = translator,
    source = source,
    reviewedBy = reviewedBy,
)

internal fun SutraPartContentDto.toDomain(): SutraPart =
    SutraPart(title = title, text = text, role = role?.toEnumOrNull<SutraPartRole>())
