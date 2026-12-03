package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer

data class PrayerSearchResultUiModel(
    val prayerId: String,
    val title: String,
    val subtitle: String,
    val matchRanges: List<IntRange>,
) {
    companion object {
        fun matchRangesOf(title: String, query: String): List<IntRange> {
            val phrase = query.foldVietnamese()
            if (phrase.isEmpty()) return emptyList()
            val folded = CharArray(title.length) { title[it].foldVietnamese() }.concatToString()
            val whole = folded.wordStarts(phrase)
            if (whole.isNotEmpty()) return whole
            return phrase.split(' ')
                .filter { it.isNotEmpty() }
                .flatMap { folded.wordStarts(it) }
                .sortedBy { it.first }
                .fold(mutableListOf()) { merged, range ->
                    val last = merged.lastOrNull()
                    if (last != null && range.first <= last.last + 1) {
                        merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)
                    } else {
                        merged += range
                    }
                    merged
                }
        }

        private fun String.wordStarts(word: String): List<IntRange> {
            val ranges = mutableListOf<IntRange>()
            var index = indexOf(word)
            while (index >= 0) {
                val isWordStart = index == 0 || !this[index - 1].isLetterOrDigit()
                if (isWordStart) ranges += index until index + word.length
                index = indexOf(word, if (isWordStart) index + word.length else index + 1)
            }
            return ranges
        }
    }
}

fun Prayer.toSearchResultUiModel(categoryNames: Map<String, String>, query: String) = PrayerSearchResultUiModel(
    prayerId = id,
    title = title,
    subtitle = categoryNames[categoryId].orEmpty(),
    matchRanges = PrayerSearchResultUiModel.matchRangesOf(title, query),
)
