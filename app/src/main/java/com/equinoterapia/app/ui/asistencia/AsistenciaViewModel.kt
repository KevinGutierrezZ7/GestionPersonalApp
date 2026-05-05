package com.equinoterapia.app.ui.asistencia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.AsistenciaService
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.domain.model.Asistencia
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AsistenciaViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    // --- Servicios y Estado ---
    private val asistenciaService = AsistenciaService()
    private var esEntrada = true

    private val _estadoAsistencia = MutableStateFlow("Estado: No has marcado")
    val estadoAsistencia: StateFlow<String> = _estadoAsistencia

    private val _listaAsistencias = MutableStateFlow<List<Asistencia>>(emptyList())
    val listaAsistencias: StateFlow<List<Asistencia>> = _listaAsistencias
    private var ultimaAsistenciaCargada: Asistencia? = null
    // --- Inicialización ---
    init {
        // Podrías llamar a cargarHistorial() aquí si quieres que cargue apenas se cree el VM
    }

    // --- Funciones Públicas (Lógica de Negocio) ---

    fun cargarUltimoEstado() {
        val idUsuario = sessionManager.getUserId()
        viewModelScope.launch {
            val resultado = asistenciaService.obtenerUltimaAsistencia(idUsuario)
            ultimaAsistenciaCargada = resultado
            actualizarEstado(resultado)
        }
    }
//    fun cargarHistorial() {
//        val idUsuario = sessionManager.getUserId()
//        viewModelScope.launch {
//            val resultado = asistenciaService.obtenerHistorial(idUsuario)
//            if (resultado != null) {
//                _listaAsistencias.value = resultado
//                actualizarEstado(resultado)
//            }else {
//                _estadoAsistencia.value = "Estado: Sin conexión"
//            }
//        }
//    }

    fun registrarMarcado(hora: String) {
        val idUsuario = sessionManager.getUserId()

        viewModelScope.launch {
            val exito: Boolean

            if (esEntrada) {
                // --- CASO ENTRADA (POST) ---
                val nuevaAsistencia = Asistencia(
                    idUsuario = idUsuario,
                    horaEntrada = hora,
                    horaSalida = null
                )
                exito = asistenciaService.enviarAsistencia(nuevaAsistencia)
            } else {
                // --- CASO SALIDA (PUT) ---
                // Buscamos el ID del último registro para cerrarlo
                val ultimoId = ultimaAsistenciaCargada?.id

                if (ultimoId != null) {
                    exito = asistenciaService.registrarSalida(ultimoId, hora)
                } else {
                    _estadoAsistencia.value = "Error: No se encontró registro para cerrar"
                    return@launch
                }
            }

            if (exito) {
                // Refrescamos todo desde el servidor para actualizar la UI
                //cargarHistorial()
                cargarUltimoEstado()
            } else {
                _estadoAsistencia.value = "Error: No se pudo actualizar en el servidor"
            }
        }
    }

    // --- Funciones Privadas / Helper ---

    private fun actualizarEstadoTrasRegistro(hora: String) {
        if (esEntrada) {
            _estadoAsistencia.value = "Estado: Entrada marcada a las $hora"
            esEntrada = false
        } else {
            _estadoAsistencia.value = "Estado: Salida marcada a las $hora"
            esEntrada = true
        }
    }

    private fun actualizarEstado(asistencia: Asistencia?) {
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (asistencia == null || asistencia.fecha != hoy) {
            _estadoAsistencia.value = "No has marcado" // Sin la palabra 'Estado:' para evitar errores de parseo
            esEntrada = true
            return
        }

        val horaSalida = asistencia.horaSalida?.takeIf { it.isNotBlank() && it != "null" && it != "[NULL]" }

        if (horaSalida == null) {
            _estadoAsistencia.value = "Entrada marcada a las ${asistencia.horaEntrada}"
            esEntrada = false
        } else {
            _estadoAsistencia.value = "Salida marcada a las $horaSalida"
            esEntrada = true
        }
    }
}