package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.content.ContentPack
import com.decoutkhanqindev.hoadang.core.content.dto.AlmanacContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.AnniversaryRulesContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.CategoryContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.HolidayContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.QuoteContentDto
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule

internal fun ContentPack.toContentInfo(): ContentInfo = ContentInfo(
    packVersion = manifest.packVersion,
    contentVersion = manifest.contentVersion,
    updatedAt = manifest.publishedAt,
    holidaysUpdatedAt = holidays.updatedAt,
    holidayYears = holidays.years.map { it.year },
)

internal fun CategoryContentDto.toDomain(count: Int): ContentCategory =
    ContentCategory(id = id, name = name, count = count, iconKey = iconKey)

internal fun HolidayContentDto.toDomain(): Holiday =
    Holiday(name = name, from = from, to = to, isDayOff = isDayOff, source = source)

internal fun QuoteContentDto.toDomain(): DailyQuote = DailyQuote(id = id, text = text, source = source, kind = kind)

internal fun AnniversaryRulesContentDto.toDomain(): AnniversaryRules = AnniversaryRules(
    firstYear = firstYear,
    finalYear = finalYear,
    leapMonthRule = leapMonthRule.toEnumOrNull<LeapMonthRule>() ?: LeapMonthRule.SAME_MONTH_REGULAR,
    missingDay30Rule = missingDay30Rule.toEnumOrNull<MissingDay30Rule>() ?: MissingDay30Rule.USE_DAY_29,
    prayerIds = prayerIds.mapNotNull { (kind, prayerId) ->
        kind.toEnumOrNull<AnniversaryKind>()?.let { it to prayerId }
    }.toMap(),
)

internal fun AlmanacContentDto.toDomain(): AlmanacRules = AlmanacRules(
    version = version,
    goodHoursByDayChi = goodHoursByDayChi.mapNotNull { (dayChi, hours) ->
        dayChi.toEnumOrNull<Chi>()?.let { chi -> chi to hours.mapNotNull { it.toEnumOrNull<Chi>() } }
    }.toMap(),
)
