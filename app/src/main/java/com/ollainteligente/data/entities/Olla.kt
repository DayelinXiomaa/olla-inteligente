package com.ollainteligente.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ollas")
data class Olla(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val personas: Int,
    val presupuesto: Double
)