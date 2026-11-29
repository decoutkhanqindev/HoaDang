package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PracticeSessionDao {
    @Insert
    suspend fun insert(entity: PracticeSessionEntity): Long

    @Query("SELECT * FROM practice_session WHERE started_at >= :fromMillis AND started_at < :toMillis ORDER BY started_at")
    fun observeBetween(fromMillis: Long, toMillis: Long): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM practice_session")
    suspend fun getAll(): List<PracticeSessionEntity>

    @Insert
    suspend fun insertAll(entities: List<PracticeSessionEntity>)

    @Query("DELETE FROM practice_session")
    suspend fun deleteAll()
}
