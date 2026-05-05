package com.equinoterapia.app.ui.usuario.datosAcademicos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.UniversidadService
import com.equinoterapia.app.data.UsuarioService
import com.equinoterapia.app.domain.model.Carrera
import com.equinoterapia.app.domain.model.DatosAcademicos
import com.equinoterapia.app.domain.model.Universidad
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class datosAcademicosViewModel @Inject constructor() : ViewModel() {

    private val universidadService = UniversidadService()
    private val usuarioService = UsuarioService()

    private val _universidades = MutableStateFlow<List<Universidad>>(emptyList())
    val universidades: StateFlow<List<Universidad>> = _universidades

    private val _carreras = MutableStateFlow<List<Carrera>>(emptyList())
    val carreras: StateFlow<List<Carrera>> = _carreras

    private val _datosGuardados = MutableStateFlow<DatosAcademicos?>(null)
    val datosGuardados: StateFlow<DatosAcademicos?> = _datosGuardados

    var carreraSeleccionadaId: Int? = null
    fun cargarUniversidades() {
        viewModelScope.launch {
            val resultado = universidadService.obtenerUniversidades()
            _universidades.value = resultado
        }
    }
    fun cargarCarreras(universidadId: Int) {
        viewModelScope.launch {
            _carreras.value = universidadService.obtenerCarreras(universidadId)
        }
    }
    fun guardarCarrera(usuarioId: Int) {
        val idCarrera = carreraSeleccionadaId ?: return
        viewModelScope.launch {
            val exito = usuarioService.actualizarCarreraUsuario(usuarioId, idCarrera)
            if (exito) {
                // Podrías usar un LiveData o StateFlow para avisar al Fragment que se guardó
                println("Guardado exitoso")
            }
        }
    }
    fun cargarDatosUsuario(usuarioId: Int) {
        viewModelScope.launch {
            val resultado = usuarioService.obtenerDatosAcademicos(usuarioId)
            if (resultado != null) {
                _datosGuardados.value = resultado
                // Importante: Guardamos el ID de carrera actual para que si el usuario
                // da a "Guardar" sin cambiar nada, no de error de nulo.
                carreraSeleccionadaId = resultado.idCarrera?.toInt()
            }
        }
    }
}


