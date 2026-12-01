package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFullSpoken
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.FilledBlock
import com.decoutkhanqindev.hoadang.core.domain.model.FilledPrayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerFillContext
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import kotlinx.datetime.LocalDate

class GetPrayerUseCase(
    private val prayerRepository: PrayerRepository,
    private val deceasedRepository: DeceasedRepository,
) {
    suspend operator fun invoke(id: String, context: PrayerFillContext): Result<FilledPrayer> = suspendRunCatching {
        val prayer = prayerRepository.get(id) ?: error("Prayer not found: $id")
        val deceased = context.deceasedId?.let { deceasedRepository.get(it) }
        val blocks = prayer.body.map { block ->
            when (block) {
                is PrayerBlock.Text -> FilledBlock.Text(block.text)
                is PrayerBlock.Field -> fill(block.field, context, deceased)
            }
        }
        FilledPrayer(prayer, blocks, blocks.filterIsInstance<FilledBlock.Missing>().map { it.field }.toSet())
    }

    private fun fill(field: PrayerField, context: PrayerFillContext, deceased: Deceased?): FilledBlock = when (field) {
        PrayerField.LUNAR_DATE -> FilledBlock.Value(field, lunarDateLine(context.date))
        PrayerField.SOLAR_DATE -> FilledBlock.Value(field, solarDate(context.date))
        PrayerField.DEVOTEE_NAME -> valueOrMissing(field, context.devoteeName)
        PrayerField.DEVOTEE_ADDRESS -> valueOrMissing(field, context.devoteeAddress)
        PrayerField.DECEASED_NAME ->
            deceased?.let { FilledBlock.Value(field, it.fullName) } ?: FilledBlock.Missing(field)
        PrayerField.DECEASED_RELATION ->
            deceased?.let { FilledBlock.RelationValue(it.relation, it.customRelation) } ?: FilledBlock.Missing(field)
    }

    private fun valueOrMissing(field: PrayerField, text: String?): FilledBlock =
        text?.trim()?.takeIf { it.isNotEmpty() }?.let { FilledBlock.Value(field, it) } ?: FilledBlock.Missing(field)

    private fun lunarDateLine(date: LocalDate): String {
        val lunar = LunarCalendar.toLunar(date)
        return lunarFullSpoken(lunar, LunarCalendar.yearCanChi(lunar.year))
    }
}
