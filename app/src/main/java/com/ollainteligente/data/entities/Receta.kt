package com.ollainteligente.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class Receta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val costoPorPersona: Double,
    val calorias: Int,
    val ingredientes: String, // Formato: "ingrediente1:cantidad,ingrediente2:cantidad"
    val tipo: String
)