package com.decoutkhanqindev.hoadang.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index

@Entity(
    tableName = "reading_state",
    primaryKeys = ["content_type", "content_id"],
    indices = [Index("last_opened_at")]
)
data class ReadingStateEntity(
    @ColumnInfo(name = "content_type")
    val contentType: String,
    @ColumnInfo(name = "content_id")
    val contentId: String,
    @ColumnInfo(name = "part_index")
    val partIndex: Int,
    @ColumnInfo(name = "char_offset")
    val charOffset: Int,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean,
    @ColumnInfo(name = "last_opened_at")
    val lastOpenedAtMillis: Long?,
)
