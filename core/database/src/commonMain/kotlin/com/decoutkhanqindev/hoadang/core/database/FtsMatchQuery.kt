package com.decoutkhanqindev.hoadang.core.database

fun ftsMatchQuery(foldedQuery: String): String? =
    ftsTerms(foldedQuery)?.joinToString(" ") { "\"$it\"*" }

fun ftsTitleMatchQuery(foldedQuery: String): String? =
    ftsTerms(foldedQuery)?.joinToString(" ") { "title_folded : \"$it\"*" }

private fun ftsTerms(foldedQuery: String): List<String>? = foldedQuery
    .map { if (it.isLetterOrDigit()) it else ' ' }
    .joinToString("")
    .split(' ')
    .filter { it.isNotEmpty() }
    .takeIf { it.isNotEmpty() }
