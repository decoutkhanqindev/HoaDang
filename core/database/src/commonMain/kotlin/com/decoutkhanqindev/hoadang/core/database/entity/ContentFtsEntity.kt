package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Fts5

@Fts5(contentEntity = Any::class, notIndexed = ["content_type", "content_id"])
@Entity(tableName = "content_fts")
data class ContentFtsEntity(
    @ColumnInfo(name = "content_type")
    val contentType: String,
    @ColumnInfo(name = "content_id")
    val contentId: String,
    @ColumnInfo(name = "title_folded")
    val titleFolded: String,
    @ColumnInfo(name = "body_folded")
    val bodyFolded: String,
)
