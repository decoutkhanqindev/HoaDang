package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Upsert
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingStateDao {
    @Query("SELECT * FROM reading_state WHERE content_type = :contentType AND content_id = :contentId")
    fun observe(contentType: String, contentId: String): Flow<ReadingStateEntity?>

    @Query("SELECT * FROM reading_state WHERE content_type = :contentType AND content_id = :contentId")
    suspend fun get(contentType: String, contentId: String): ReadingStateEntity?

    @Upsert
    suspend fun upsert(entity: ReadingStateEntity)

    @Query("SELECT * FROM reading_state WHERE content_type = :contentType AND is_favorite = 1 ORDER BY last_opened_at DESC, content_id")
    fun observeFavorites(contentType: String): Flow<List<ReadingStateEntity>>

    @Query("SELECT * FROM reading_state WHERE content_type = :contentType AND last_opened_at IS NOT NULL ORDER BY last_opened_at DESC LIMIT :limit")
    fun observeRecent(contentType: String, limit: Int): Flow<List<ReadingStateEntity>>

    @Query("SELECT * FROM reading_state WHERE content_type = :contentType AND last_opened_at IS NOT NULL AND (part_index > 0 OR char_offset > 0) ORDER BY last_opened_at DESC LIMIT 1")
    fun observeLatestOpened(contentType: String): Flow<ReadingStateEntity?>

    @Query("SELECT * FROM reading_state")
    suspend fun getAll(): List<ReadingStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ReadingStateEntity>)

    @Query("DELETE FROM reading_state")
    suspend fun deleteAll()
}
