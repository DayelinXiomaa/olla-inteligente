package com.ollainteligente.data.dao

import androidx.room.*
import com.ollainteligente.data.entities.MenuSemanal
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuSemanalDao {
    @Query("SELECT * FROM menu_semanal WHERE idOlla = :idOlla ORDER BY dia")
    fun getMenuByOlla(idOlla: Int): Flow<List<MenuSemanal>>

    @Query("DELETE FROM menu_semanal WHERE idOlla = :idOlla")
    suspend fun deleteMenuByOlla(idOlla: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuList(menus: List<MenuSemanal>)

    @Delete
    suspend fun deleteMenu(menu: MenuSemanal)
}