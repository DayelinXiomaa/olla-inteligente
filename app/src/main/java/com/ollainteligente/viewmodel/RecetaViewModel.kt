package com.ollainteligente.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ollainteligente.data.AppDatabase
import com.ollainteligente.data.entities.Receta
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetaViewModel(application: Application) : AndroidViewModel(application) {
    private val recetaDao = AppDatabase.getDatabase(application).recetaDao()

    val recetas = recetaDao.getAllRecetas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertReceta(receta: Receta) {
        viewModelScope.launch {
            recetaDao.insertReceta(receta)
        }
    }

    fun updateReceta(receta: Receta) {
        viewModelScope.launch {
            recetaDao.updateReceta(receta)
        }
    }

    fun deleteReceta(receta: Receta) {
        viewModelScope.launch {
            recetaDao.deleteReceta(receta)
        }
    }

    suspend fun getRecetaById(id: Int): Receta? {
        return recetaDao.getRecetaById(id)
    }
}