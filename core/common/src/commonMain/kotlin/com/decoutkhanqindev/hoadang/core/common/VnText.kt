package com.decoutkhanqindev.hoadang.core.common

private val VIETNAMESE_FOLD_MAP = mapOf(
    'À' to 'a', 'Á' to 'a', 'Ả' to 'a', 'Ã' to 'a', 'Ạ' to 'a',
    'à' to 'a', 'á' to 'a', 'ả' to 'a', 'ã' to 'a', 'ạ' to 'a',
    'Ă' to 'a', 'ă' to 'a',
    'Ắ' to 'a', 'ắ' to 'a', 'Ằ' to 'a', 'ằ' to 'a', 'Ẳ' to 'a', 'ẳ' to 'a',
    'Ẵ' to 'a', 'ẵ' to 'a', 'Ặ' to 'a', 'ặ' to 'a',
    'Â' to 'a', 'â' to 'a',
    'Ấ' to 'a', 'ấ' to 'a', 'Ầ' to 'a', 'ầ' to 'a', 'Ẩ' to 'a', 'ẩ' to 'a',
    'Ẫ' to 'a', 'ẫ' to 'a', 'Ậ' to 'a', 'ậ' to 'a',
    'Đ' to 'd', 'đ' to 'd',
    'È' to 'e', 'É' to 'e', 'Ẻ' to 'e', 'Ẽ' to 'e', 'Ẹ' to 'e',
    'è' to 'e', 'é' to 'e', 'ẻ' to 'e', 'ẽ' to 'e', 'ẹ' to 'e',
    'Ê' to 'e', 'ê' to 'e',
    'Ế' to 'e', 'ế' to 'e', 'Ề' to 'e', 'ề' to 'e', 'Ể' to 'e', 'ể' to 'e',
    'Ễ' to 'e', 'ễ' to 'e', 'Ệ' to 'e', 'ệ' to 'e',
    'Ì' to 'i', 'Í' to 'i', 'Ỉ' to 'i', 'Ĩ' to 'i', 'Ị' to 'i',
    'ì' to 'i', 'í' to 'i', 'ỉ' to 'i', 'ĩ' to 'i', 'ị' to 'i',
    'Ò' to 'o', 'Ó' to 'o', 'Ỏ' to 'o', 'Õ' to 'o', 'Ọ' to 'o',
    'ò' to 'o', 'ó' to 'o', 'ỏ' to 'o', 'õ' to 'o', 'ọ' to 'o',
    'Ô' to 'o', 'ô' to 'o',
    'Ố' to 'o', 'ố' to 'o', 'Ồ' to 'o', 'ồ' to 'o', 'Ổ' to 'o', 'ổ' to 'o',
    'Ỗ' to 'o', 'ỗ' to 'o', 'Ộ' to 'o', 'ộ' to 'o',
    'Ơ' to 'o', 'ơ' to 'o',
    'Ớ' to 'o', 'ớ' to 'o', 'Ờ' to 'o', 'ờ' to 'o', 'Ở' to 'o', 'ở' to 'o',
    'Ỡ' to 'o', 'ỡ' to 'o', 'Ợ' to 'o', 'ợ' to 'o',
    'Ù' to 'u', 'Ú' to 'u', 'Ủ' to 'u', 'Ũ' to 'u', 'Ụ' to 'u',
    'ù' to 'u', 'ú' to 'u', 'ủ' to 'u', 'ũ' to 'u', 'ụ' to 'u',
    'Ư' to 'u', 'ư' to 'u',
    'Ứ' to 'u', 'ứ' to 'u', 'Ừ' to 'u', 'ừ' to 'u', 'Ử' to 'u', 'ử' to 'u',
    'Ữ' to 'u', 'ữ' to 'u', 'Ự' to 'u', 'ự' to 'u',
    'Ỳ' to 'y', 'Ý' to 'y', 'Ỷ' to 'y', 'Ỹ' to 'y', 'Ỵ' to 'y',
    'ỳ' to 'y', 'ý' to 'y', 'ỷ' to 'y', 'ỹ' to 'y', 'ỵ' to 'y'
)

private val COMBINING_MARKS = '\u0300'..'\u036F'

fun Char.foldVietnamese(): Char = VIETNAMESE_FOLD_MAP[this] ?: lowercaseChar()

fun String.foldVietnamese(): String {
    val result = StringBuilder(length)
    var pendingSpace = false
    for (char in this) {
        when {
            char in COMBINING_MARKS -> Unit
            char.isWhitespace() -> pendingSpace = result.isNotEmpty()
            else -> {
                if (pendingSpace) result.append(' ')
                pendingSpace = false
                result.append(char.foldVietnamese())
            }
        }
    }
    return result.toString()
}

fun String.foldedMatchRanges(query: String): List<IntRange> {
    val phrase = query.foldVietnamese()
    if (phrase.isEmpty()) return emptyList()
    val folded = CharArray(length) { this[it].foldVietnamese() }.concatToString()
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
