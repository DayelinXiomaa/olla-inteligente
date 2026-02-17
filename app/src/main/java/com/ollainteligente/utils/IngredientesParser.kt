package com.ollainteligente.utils

data class Ingrediente(
    val nombre: String,
    val cantidadPorPersona: Double, // en kg o litros
    val cantidadTotal: Double
)

object IngredientesParser {

    fun parsearIngredientes(ingredientesStr: String, personas: Int): List<Ingrediente> {
        return ingredientesStr.split(",").mapNotNull { item ->
            val partes = item.split(":")
            if (partes.size == 2) {
                val nombre = partes[0].trim()
                val cantidad = partes[1].trim().toDoubleOrNull() ?: 0.0
                val cantidadTotal = cantidad * personas

                Ingrediente(
                    nombre = nombre.capitalize(),
                    cantidadPorPersona = cantidad,
                    cantidadTotal = cantidadTotal
                )
            } else null
        }
    }

    fun formatearCantidad(cantidad: Double): String {
        return when {
            cantidad >= 1.0 -> String.format("%.2f kg", cantidad)
            cantidad >= 0.001 -> String.format("%.0f g", cantidad * 1000)
            else -> String.format("%.1f g", cantidad * 1000)
        }
    }
}