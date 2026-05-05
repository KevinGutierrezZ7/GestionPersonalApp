package com.equinoterapia.app.ui.usuario.datosPersonales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.UsuarioService
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.domain.model.Persona
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class datosPersonalesViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val usuarioService: UsuarioService // Inyectado
) : ViewModel() {

    private val _personaData = MutableStateFlow<Persona?>(null)
    val personaData: StateFlow<Persona?> = _personaData

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _updateSuccess = MutableStateFlow<Boolean?>(null)
    val updateSuccess: StateFlow<Boolean?> = _updateSuccess

    fun cargarDatosPersonales() {
        val idUsuario = sessionManager.getUserId()
        if (idUsuario == -1) return // Validación simple

        viewModelScope.launch {
            val resultado = usuarioService.obtenerDatosPersonales(idUsuario)
            if (resultado != null) {
                _personaData.value = resultado
            } else {
                _error.value = "No se pudieron obtener los datos"
            }
        }
    }

    fun guardarCambios(persona: Persona) {
        val idUsuario = sessionManager.getUserId()
        if (idUsuario == -1) return

        viewModelScope.launch {
            val resultado = usuarioService.actualizarDatosPersonales(idUsuario, persona)
            if (resultado != null) {
                _personaData.value = resultado // Actualizamos el estado local con lo que devolvió el server
                _updateSuccess.value = true
            } else {
                _error.value = "Error al guardar los datos"
                _updateSuccess.value = false
            }
        }
    }

    // Para resetear el estado del mensaje de éxito tras mostrarlo
    fun resetUpdateStatus() {
        _updateSuccess.value = null
    }

}