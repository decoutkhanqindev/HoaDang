package com.decoutkhanqindev.hoadang.core.common

import co.touchlab.kermit.Logger

interface Tag {
    val tag: String get() = this::class.simpleName ?: ""
}

fun log(tag: String): Logger = Logger.withTag(tag)
