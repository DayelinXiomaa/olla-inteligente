package com.ollainteligente.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ollainteligente.data.AppDatabase
import com.ollainteligente.data.entities.Tip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TipViewModel(application: Application) : AndroidViewModel(application) {
    private val tipDao = AppDatabase.getDatabase(application).tipDao()

    private val _tipDelDia = MutableStateFlow<Tip?>(null)
    val tipDelDia: StateFlow<Tip?> = _tipDelDia

    init {
        cargarTipAleatorio()
    }

    fun cargarTipAleatorio() {
        viewModelScope.launch {
            _tipDelDia.value = tipDao.getRandomTip()
        }
    }
}