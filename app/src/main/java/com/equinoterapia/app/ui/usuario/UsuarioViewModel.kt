package com.equinoterapia.app.ui.usuario

import androidx.lifecycle.ViewModel
import com.equinoterapia.app.data.providers.UsuarioProvider
import com.equinoterapia.app.domain.model.PerfilOpcion
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val usuarioProvider: UsuarioProvider
) : ViewModel() {

    private var _opciones = MutableStateFlow<List<PerfilOpcion>>(emptyList())
    val opciones: StateFlow<List<PerfilOpcion>> = _opciones

    init {
        cargarOpciones()
    }

    private fun cargarOpciones() {
        _opciones.value = usuarioProvider.getOpcionesPerfil()
    }
}