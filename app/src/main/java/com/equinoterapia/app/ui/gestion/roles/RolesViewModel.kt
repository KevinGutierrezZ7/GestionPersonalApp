package com.equinoterapia.app.ui.gestion.roles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.GestionService
import com.equinoterapia.app.domain.model.ResumenRol
import com.equinoterapia.app.domain.model.Rol
import com.equinoterapia.app.domain.model.UsuarioDetalle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class RolesViewModel @Inject constructor(private val gestionService: GestionService) : ViewModel() {

    private var listaOriginal: List<UsuarioDetalle> = emptyList()

    private var _personal = MutableStateFlow<List<UsuarioDetalle>>(emptyList())
    val personal: StateFlow<List<UsuarioDetalle>> = _personal

    private var _resumenRoles = MutableStateFlow<List<ResumenRol>>(emptyList())
    val resumenRoles: StateFlow<List<ResumenRol>> = _resumenRoles

    private val _roles = MutableStateFlow<List<Rol>>(emptyList())
    val roles: StateFlow<List<Rol>> = _roles

    // Estado para saber si estamos cargando (útil para la UI)
    private var _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { cargarDatos() }

    fun cargarDatos() {
        obtenerPersonal()
        obtenerResumen()
    }

    fun obtenerPersonal() {
        viewModelScope.launch {
            _isLoading.value = true
            val resultado = gestionService.listarPersonal()
            if (resultado != null) {
                // OPTIMIZACIÓN: Ordenar en un hilo secundario para no trabar la UI
                listaOriginal = withContext(Dispatchers.Default) {
                    ordenarPorNombreCompleto(resultado)
                }
                _personal.value = listaOriginal
            }
            _isLoading.value = false
        }
    }

    fun filtrarUsuarios(query: String) {
        viewModelScope.launch(Dispatchers.Default) { // Filtrar en background
            val listaFiltrada = if (query.isEmpty()) {
                listaOriginal
            } else {
                val q = query.lowercase()
                listaOriginal.filter { usuario ->
                    val nombreCompleto = "${usuario.nombre} ${usuario.apellidoPaterno} ${usuario.apellidoMaterno}".lowercase()
                    nombreCompleto.contains(q)
                }
            }
            _personal.value = listaFiltrada
        }
    }

    // Cambié el ordenamiento para que sea más eficiente
    private fun ordenarPorNombreCompleto(lista: List<UsuarioDetalle>): List<UsuarioDetalle> {
        return lista.sortedWith(
            compareBy<UsuarioDetalle> { it.estado?.lowercase() == "inactivo" } // Inactivos al final
                .thenBy { it.nombre?.lowercase() }
                .thenBy { it.apellidoPaterno?.lowercase() }
        )
    }

    fun obtenerResumen() {
        viewModelScope.launch {
            val resultado = gestionService.obtenerResumenRoles()
            if (resultado != null) {
                _resumenRoles.value = resultado
            }
        }
    }

    fun actualizarEstado(usuarioId: Long, nuevoEstado: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val exito = gestionService.cambiarEstado(usuarioId, nuevoEstado)
            if (exito) {
                cargarDatos()
            } else {
                _isLoading.value = false
            }
        }
    }
    fun cargarRolesParaAsignacion() {
        viewModelScope.launch {
            val lista = gestionService.obtenerRoles()
            _roles.value = lista
        }
    }
    fun asignarRol(idUsuario: Long, idRol: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val exito = gestionService.asignarNuevoRol(idUsuario, idRol)
            if (exito) {
                cargarDatos() // Refrescamos la lista principal y contadores
            }
            onResult(exito)
            _isLoading.value = false
        }
    }
}