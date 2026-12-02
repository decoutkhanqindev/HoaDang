package com.decoutkhanqindev.hoadang.core.content

import com.decoutkhanqindev.hoadang.core.content.dto.AlmanacContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.AnniversaryRulesContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.CategoryContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.HolidaysContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.ManifestContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.PhraseContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.OccasionContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.PrayerContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.QuoteContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.SutraContentDto

data class ContentPack(
    val manifest: ManifestContentDto,
    val prayerCategories: List<CategoryContentDto>,
    val prayers: List<PrayerContentDto>,
    val sutraCategories: List<CategoryContentDto>,
    val sutras: List<SutraContentDto>,
    val occasions: List<OccasionContentDto>,
    val holidays: HolidaysContentDto,
    val quotes: List<QuoteContentDto>,
    val almanac: AlmanacContentDto,
    val anniversaryRules: AnniversaryRulesContentDto,
    val phrases: List<PhraseContentDto> = emptyList(),
)
