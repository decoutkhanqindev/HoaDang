package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeLine
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository

class GetDevoteeLineUseCase(
    private val prayerRepository: PrayerRepository,
) {
    suspend operator fun invoke(): Result<DevoteeLine?> = suspendRunCatching {
        val prayer = prayerRepository.get(PRAYER_ID) ?: return@suspendRunCatching null
        extractDevoteeLine(prayer)
    }

    private fun extractDevoteeLine(prayer: Prayer): DevoteeLine? {
        val body = prayer.body
        var nameIndex = -1
        var addressIndex = -1

        for ((index, block) in body.withIndex()) {
            when {
                block is PrayerBlock.Field && block.field == PrayerField.DEVOTEE_NAME && nameIndex == -1 -> nameIndex = index
                block is PrayerBlock.Field && block.field == PrayerField.DEVOTEE_ADDRESS && addressIndex == -1 -> addressIndex = index
            }
        }

        if (nameIndex == -1 || addressIndex == -1 || addressIndex < nameIndex) return null

        val beforeName = extractBeforeName(body, nameIndex)
        val betweenNameAndAddress = extractBetween(body, nameIndex, addressIndex)
        val afterAddress = extractAfterAddress(body, addressIndex)

        return DevoteeLine(beforeName, betweenNameAndAddress, afterAddress)
    }

    private fun extractBeforeName(body: List<PrayerBlock>, nameIndex: Int): String {
        val textParts = mutableListOf<String>()
        for (i in nameIndex - 1 downTo 0) {
            val block = body[i]
            if (block is PrayerBlock.Field) break
            if (block is PrayerBlock.Text) textParts.add(0, block.text)
        }
        val combined = textParts.joinToString("")
        val lastSentenceEnd = combined.lastIndexOfAny(SENTENCE_END_CHARS)
        return if (lastSentenceEnd >= 0) {
            combined.substring(lastSentenceEnd + 1).trimStart()
        } else {
            combined.trimStart()
        }
    }

    private fun extractBetween(body: List<PrayerBlock>, nameIndex: Int, addressIndex: Int): String {
        val textParts = mutableListOf<String>()
        for (i in (nameIndex + 1) until addressIndex) {
            val block = body[i]
            if (block is PrayerBlock.Text) textParts.add(block.text)
        }
        return textParts.joinToString("")
    }

    private fun extractAfterAddress(body: List<PrayerBlock>, addressIndex: Int): String {
        val textParts = mutableListOf<String>()
        for (i in addressIndex + 1 until body.size) {
            val block = body[i]
            if (block is PrayerBlock.Field) break
            if (block is PrayerBlock.Text) textParts.add(block.text)
        }
        val combined = textParts.joinToString("")
        val firstSentenceEnd = combined.indexOfAny(SENTENCE_END_CHARS)
        return if (firstSentenceEnd >= 0) {
            combined.substring(0, firstSentenceEnd + 1)
        } else {
            combined.trimEnd()
        }
    }

    companion object {
        const val PRAYER_ID = "van_khan_mung1"
        private val SENTENCE_END_CHARS = charArrayOf('.', '!', '?', '\n')
    }
}
