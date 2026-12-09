package com.decoutkhanqindev.hoadang.core.domain.model

data class CustomOffering(val id: Long, val key: String, val text: String) {
    val checkIndex: Int get() = -id.toInt()
}
