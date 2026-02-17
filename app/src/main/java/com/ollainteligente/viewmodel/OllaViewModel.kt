package com.ollainteligente.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ollainteligente.data.AppDatabase
import com.ollainteligente.data.entities.Olla
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OllaViewModel(application: Application) : AndroidViewModel(application) {
    private val ollaDao = AppDatabase.getDatabase(application).ollaDao()

    val ollas = ollaDao.getAllOllas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertOlla(olla: Olla) {
        viewModelScope.launch {
            ollaDao.insertOlla(olla)
        }
    }

    fun updateOlla(olla: Olla) {
        viewModelScope.launch {
            ollaDao.updateOlla(olla)
        }
    }

    fun deleteOlla(olla: Olla) {
        viewModelScope.launch {
            ollaDao.deleteOlla(olla)
        }
    }

    suspend fun getOllaById(id: Int): Olla? {
        return ollaDao.getOllaById(id)
    }
}