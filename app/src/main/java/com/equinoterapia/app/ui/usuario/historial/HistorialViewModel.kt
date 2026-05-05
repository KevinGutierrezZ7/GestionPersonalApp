package com.equinoterapia.app.ui.usuario.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.AsistenciaService
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.domain.model.Asistencia
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorialViewModel  @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val asistenciaService = AsistenciaService()


    // Cambia esto en tu ViewModel
    private val _listaAsistencias = MutableStateFlow<List<Asistencia>>(emptyList())
    val listaAsistencias: StateFlow<List<Asistencia>> = _listaAsistencias

    // 1. Nuevo StateFlow para el total de horas
    private val _totalHoras = MutableStateFlow<String>("00:00:00")
    val totalHoras: StateFlow<String> = _totalHoras

    fun cargarHistorial() {
        val idUsuario = sessionManager.getUserId()
        viewModelScope.launch {
           val resultado = asistenciaService.obtenerHistorial(idUsuario)
            if (resultado != null) {
                _listaAsistencias.value = resultado.reversed()
            }
            //  Cargar el total de horas acumuladas
            val total = asistenciaService.obtenerTotalHoras(idUsuario)
            if (total != null) {
                _totalHoras.value = total.totalAcumulado
            }
        }
    }

}