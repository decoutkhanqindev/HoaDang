package com.decoutkhanqindev.hoadang.core.database

fun ftsMatchQuery(foldedQuery: String): String? {
    val terms = foldedQuery
        .map { if (it.isLetterOrDigit()) it else ' ' }
        .joinToString("")
        .split(' ')
        .filter { it.isNotEmpty() }
    return terms.takeIf { it.isNotEmpty() }?.joinToString(" ") { "\"$it\"*" }
}
