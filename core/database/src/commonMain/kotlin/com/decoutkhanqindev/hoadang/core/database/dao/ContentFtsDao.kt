package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsMatch

@Dao
abstract class ContentFtsDao {
    @Insert
    abstract suspend fun insertAll(rows: List<ContentFtsEntity>)

    @Query("DELETE FROM content_fts")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(rows: List<ContentFtsEntity>) {
        deleteAll()
        insertAll(rows)
    }

    @Query("SELECT content_type, content_id FROM content_fts WHERE content_fts MATCH :match AND content_type = :contentType ORDER BY rank")
    abstract suspend fun search(match: String, contentType: String): List<ContentFtsMatch>

    @Query("SELECT COUNT(*) FROM content_fts")
    abstract suspend fun count(): Int
}
