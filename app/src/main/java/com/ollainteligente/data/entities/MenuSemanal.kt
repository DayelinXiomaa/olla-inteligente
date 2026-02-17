package com.ollainteligente.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "menu_semanal",
    foreignKeys = [
        ForeignKey(
            entity = Olla::class,
            parentColumns = ["id"],
            childColumns = ["idOlla"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Receta::class,
            parentColumns = ["id"],
            childColumns = ["idReceta"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MenuSemanal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val idOlla: Int,
    val dia: String,
    val idReceta: Int
)