package com.ollainteligente.data.dao

import androidx.room.*
import com.ollainteligente.data.entities.Tip
import kotlinx.coroutines.flow.Flow

@Dao
interface TipDao {
    @Query("SELECT * FROM tips ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomTip(): Tip?

    @Query("SELECT * FROM tips")
    fun getAllTips(): Flow<List<Tip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTips(tips: List<Tip>)
}