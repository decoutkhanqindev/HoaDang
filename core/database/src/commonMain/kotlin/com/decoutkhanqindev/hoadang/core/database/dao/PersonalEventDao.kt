package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.decoutkhanqindev.hoadang.core.database.entity.PersonalEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalEventDao {
    @Query("SELECT * FROM personal_event ORDER BY id")
    fun observeAll(): Flow<List<PersonalEventEntity>>

    @Query("SELECT * FROM personal_event WHERE id = :id")
    suspend fun get(id: Long): PersonalEventEntity?

    @Query("SELECT * FROM personal_event ORDER BY id")
    suspend fun getAll(): List<PersonalEventEntity>

    @Insert
    suspend fun insert(entity: PersonalEventEntity): Long

    @Update
    suspend fun update(entity: PersonalEventEntity)

    @Query("DELETE FROM personal_event WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert
    suspend fun insertAll(entities: List<PersonalEventEntity>)

    @Query("DELETE FROM personal_event")
    suspend fun deleteAll()
}
