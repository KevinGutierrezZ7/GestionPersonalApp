package com.equinoterapia.app.ui.gestion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.GestionService
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class GestionViewModel @Inject constructor(
    private val gestionService: GestionService
) : ViewModel() {

    private val _rolActualizado = MutableLiveData<Boolean>()
    val rolActualizado: LiveData<Boolean> get() = _rolActualizado

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun guardarNuevoRol(idUsuario: Long, idRol: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val resultado = gestionService.asignarNuevoRol(idUsuario, idRol)
            _rolActualizado.value = resultado
            _isLoading.value = false
        }
    }
}