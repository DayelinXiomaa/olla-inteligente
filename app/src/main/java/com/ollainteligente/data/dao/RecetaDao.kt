package com.ollainteligente.data.dao

import androidx.room.*
import com.ollainteligente.data.entities.Receta
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {
    @Query("SELECT * FROM recetas ORDER BY nombre ASC")
    fun getAllRecetas(): Flow<List<Receta>>

    @Query("SELECT * FROM recetas WHERE tipo = :tipo")
    fun getRecetasByTipo(tipo: String): Flow<List<Receta>>

    @Query("SELECT * FROM recetas WHERE id = :id")
    suspend fun getRecetaById(id: Int): Receta?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceta(receta: Receta)

    @Update
    suspend fun updateReceta(receta: Receta)

    @Delete
    suspend fun deleteReceta(receta: Receta)
}