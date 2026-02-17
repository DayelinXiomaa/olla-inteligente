package com.ollainteligente.utils

import com.ollainteligente.data.entities.MenuSemanal
import com.ollainteligente.data.entities.Olla
import com.ollainteligente.data.entities.Receta
import kotlin.random.Random

object MenuGenerator {
    private val diasSemana = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

    fun generarMenuSemanal(olla: Olla, recetas: List<Receta>): List<MenuSemanal> {
        println("🔍 Generando menú para: ${olla.nombre}")
        println("🔍 Personas: ${olla.personas}")
        println("🔍 Presupuesto total: S/ ${olla.presupuesto}")
        println("🔍 Recetas disponibles: ${recetas.size}")

        if (recetas.isEmpty()) {
            println("❌ No hay recetas disponibles")
            return emptyList()
        }

        val menu = mutableListOf<MenuSemanal>()
        val presupuestoDiario = olla.presupuesto / diasSemana.size

        println("🔍 Presupuesto diario: S/ ${String.format("%.2f", presupuestoDiario)}")

        // PASO 1: Filtrar recetas que se ajusten al presupuesto diario
        val recetasViables = recetas.filter {
            val costoDiario = it.costoPorPersona * olla.personas
            costoDiario <= presupuestoDiario * 1.15 // Permitir 15% de margen
        }

        println("✅ Recetas viables (dentro del presupuesto): ${recetasViables.size}")

        // PASO 2: Si no hay recetas viables, usar las más baratas
        val recetasParaUsar = if (recetasViables.isEmpty()) {
            println("⚠️ No hay recetas dentro del presupuesto, usando las más económicas")
            recetas.sortedBy { it.costoPorPersona * olla.personas }
                .take(diasSemana.size.coerceAtMost(recetas.size))
        } else {
            // Ordenar recetas viables por costo (de menor a mayor)
            recetasViables.sortedBy { it.costoPorPersona * olla.personas }
        }

        println("📊 Recetas seleccionadas para el menú:")
        recetasParaUsar.take(6).forEach { receta ->
            val costo = receta.costoPorPersona * olla.personas
            println("  - ${receta.nombre}: S/${String.format("%.2f", costo)}")
        }

        // PASO 3: Mezclar recetas para dar variedad (pero manteniendo las económicas)
        val recetasMezcladas = recetasParaUsar.shuffled(Random(System.currentTimeMillis()))

        // PASO 4: Generar el menú con variedad
        diasSemana.forEachIndexed { index, dia ->
            val receta = recetasMezcladas[index % recetasMezcladas.size]

            val costoDiario = receta.costoPorPersona * olla.personas
            menu.add(
                MenuSemanal(
                    idOlla = olla.id,
                    dia = dia,
                    idReceta = receta.id
                )
            )
            println("✅ $dia → ${receta.nombre} (S/${String.format("%.2f", costoDiario)})")
        }

        // PASO 5: Calcular y mostrar costo total
        val costoTotalSemanal = menu.sumOf { menuItem ->
            val receta = recetas.find { it.id == menuItem.idReceta }
            (receta?.costoPorPersona ?: 0.0) * olla.personas
        }

        println("💰 Costo total semanal: S/${String.format("%.2f", costoTotalSemanal)}")
        println("📊 Presupuesto disponible: S/${String.format("%.2f", olla.presupuesto)}")

        if (costoTotalSemanal <= olla.presupuesto) {
            val ahorro = olla.presupuesto - costoTotalSemanal
            println("✅ ¡Dentro del presupuesto! Ahorro: S/${String.format("%.2f", ahorro)}")
        } else {
            val exceso = costoTotalSemanal - olla.presupuesto
            println("⚠️ Excede presupuesto por: S/${String.format("%.2f", exceso)}")
        }

        println("🎉 Menú generado con ${menu.size} días")
        return menu
    }

    fun calcularCostoTotal(menus: List<MenuSemanal>, recetas: List<Receta>, personas: Int): Double {
        return menus.sumOf { menu ->
            val receta = recetas.find { it.id == menu.idReceta }
            (receta?.costoPorPersona ?: 0.0) * personas
        }
    }
}