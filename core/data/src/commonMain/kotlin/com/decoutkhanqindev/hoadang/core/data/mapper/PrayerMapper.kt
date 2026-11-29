package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.content.dto.PrayerContentDto
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField

private val FIELD_PATTERN = Regex("""\{\{([a-z_]+)\}\}""")

internal fun PrayerContentDto.toDomain(): Prayer = Prayer(
    id = id,
    code = code,
    title = title,
    categoryId = categoryId,
    minutes = minutes,
    whenToUse = whenToUse,
    offerings = offerings.map { it.toDomain() },
    body = prayerBlocks(body),
    source = source,
    reviewedBy = reviewedBy,
    reviewedAt = reviewedAt,
)

internal fun prayerBlocks(body: String): List<PrayerBlock> {
    val blocks = mutableListOf<PrayerBlock>()
    var textStart = 0
    for (match in FIELD_PATTERN.findAll(body)) {
        val field = match.groupValues[1].toEnumOrNull<PrayerField>() ?: continue
        if (match.range.first > textStart) blocks += PrayerBlock.Text(body.substring(textStart, match.range.first))
        blocks += PrayerBlock.Field(field)
        textStart = match.range.last + 1
    }
    if (textStart < body.length) blocks += PrayerBlock.Text(body.substring(textStart))
    return blocks
}

internal fun prayerPlainText(body: String): String = FIELD_PATTERN.replace(body, " ")
