package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.DayDeity
import com.decoutkhanqindev.hoadang.core.domain.calendar.DayOfficer
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMansion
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
import kotlinx.datetime.LocalDate

internal fun ContentPack.toContentInfo(hasUpdateSource: Boolean): ContentInfo = ContentInfo(
    packVersion = manifest.packVersion,
    contentVersion = manifest.contentVersion,
    updatedAt = manifest.publishedAt,
    holidaysUpdatedAt = holidays.updatedAt,
    holidayYears = holidays.years.map { it.year },
    hasUpdateSource = hasUpdateSource,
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
    firstDeityDayChiByMonthChi = firstDeityDayChiByMonthChi.mapNotNull { (monthChi, dayChi) ->
        val month = monthChi.toEnumOrNull<Chi>() ?: return@mapNotNull null
        dayChi.toEnumOrNull<Chi>()?.let { month to it }
    }.toMap(),
    deities = deities.map { DayDeity(name = it.name, isAuspicious = it.isAuspicious) },
    officers = officers.map { DayOfficer(name = it.name, goodFor = it.goodFor, avoidFor = it.avoidFor) },
    mansionStartDate = mansionStartDate?.let { LocalDate.Formats.ISO.parseOrNull(it) },
    mansions = mansions.map { LunarMansion(name = it.name, isGood = it.isGood) },
    clashingCansByDayCan = clashingCansByDayCan.mapNotNull { (dayCan, clashingCans) ->
        dayCan.toEnumOrNull<Can>()?.let { can -> can to clashingCans.mapNotNull { it.toEnumOrNull<Can>() } }
    }.toMap(),
)
