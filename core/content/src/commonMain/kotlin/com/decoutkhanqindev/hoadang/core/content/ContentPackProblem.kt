package com.decoutkhanqindev.hoadang.core.content

sealed interface ContentPackProblem {
    data class MissingFile(val name: String) : ContentPackProblem
    data class UnsupportedSchema(val schemaVersion: Int) : ContentPackProblem
    data class ShaMismatch(val name: String) : ContentPackProblem
    data class ParseFailed(val name: String) : ContentPackProblem
    data class CountDropped(val name: String, val before: Int, val after: Int) : ContentPackProblem
}
