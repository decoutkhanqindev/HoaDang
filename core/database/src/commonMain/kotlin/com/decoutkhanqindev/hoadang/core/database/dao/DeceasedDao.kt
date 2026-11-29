package com.decoutkhanqindev.hoadang.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeceasedDao {
    @Query("SELECT * FROM deceased ORDER BY death_month, death_day, id")
    fun observeAll(): Flow<List<DeceasedEntity>>

    @Query("SELECT * FROM deceased WHERE id = :id")
    suspend fun get(id: Long): DeceasedEntity?

    @Query("SELECT * FROM deceased ORDER BY id")
    suspend fun getAll(): List<DeceasedEntity>

    @Insert
    suspend fun insert(entity: DeceasedEntity): Long

    @Update
    suspend fun update(entity: DeceasedEntity)

    @Query("DELETE FROM deceased WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert
    suspend fun insertAll(entities: List<DeceasedEntity>)

    @Query("DELETE FROM deceased")
    suspend fun deleteAll()
}
