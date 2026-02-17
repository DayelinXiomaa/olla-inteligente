package com.ollainteligente.data.dao

import androidx.room.*
import com.ollainteligente.data.entities.Olla
import kotlinx.coroutines.flow.Flow

@Dao
interface OllaDao {
    @Query("SELECT * FROM ollas ORDER BY nombre ASC")
    fun getAllOllas(): Flow<List<Olla>>

    @Query("SELECT * FROM ollas WHERE id = :id")
    suspend fun getOllaById(id: Int): Olla?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOlla(olla: Olla)

    @Update
    suspend fun updateOlla(olla: Olla)

    @Delete
    suspend fun deleteOlla(olla: Olla)
}
