package com.ollainteligente.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ollainteligente.data.AppDatabase
import com.ollainteligente.data.entities.MenuSemanal
import com.ollainteligente.data.entities.Olla
import com.ollainteligente.utils.MenuGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MenuViewModel(application: Application) : AndroidViewModel(application) {
    private val menuDao = AppDatabase.getDatabase(application).menuSemanalDao()
    private val recetaDao = AppDatabase.getDatabase(application).recetaDao()

    private val _menuActual = MutableStateFlow<List<MenuSemanal>>(emptyList())
    val menuActual: StateFlow<List<MenuSemanal>> = _menuActual

    fun getMenuByOlla(idOlla: Int) = menuDao.getMenuByOlla(idOlla)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun generarMenuAutomatico(olla: Olla) {
        viewModelScope.launch {
            try {
                // Obtener todas las recetas usando .first() en lugar de collect
                val recetas = recetaDao.getAllRecetas().first()

                if (recetas.isEmpty()) {
                    println("⚠️ No hay recetas disponibles")
                    return@launch
                }

                println("✅ Recetas encontradas: ${recetas.size}")

                // Generar menú
                val menu = MenuGenerator.generarMenuSemanal(olla, recetas)

                if (menu.isEmpty()) {
                    println("⚠️ No se pudo generar el menú")
                    return@launch
                }

                println("✅ Menú generado: ${menu.size} días")

                // Borrar menú anterior
                menuDao.deleteMenuByOlla(olla.id)

                // Insertar nuevo menú
                menuDao.insertMenuList(menu)

                println("✅ Menú guardado exitosamente")
            } catch (e: Exception) {
                println("❌ Error al generar menú: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun deleteMenu(menu: MenuSemanal) {
        viewModelScope.launch {
            menuDao.deleteMenu(menu)
        }
    }
}