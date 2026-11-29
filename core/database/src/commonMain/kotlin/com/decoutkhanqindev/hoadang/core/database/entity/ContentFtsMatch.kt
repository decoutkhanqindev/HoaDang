package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo

data class ContentFtsMatch(
    @ColumnInfo(name = "content_type")
    val contentType: String,
    @ColumnInfo(name = "content_id")
    val contentId: String,
)
