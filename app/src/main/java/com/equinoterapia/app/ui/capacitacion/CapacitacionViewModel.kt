package com.equinoterapia.app.ui.capacitacion

import androidx.lifecycle.ViewModel
import com.equinoterapia.app.data.providers.CapacitacionProvider
import com.equinoterapia.app.domain.model.CapacitacionInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class CapacitacionViewModel  @Inject constructor(capacitacionProvider: CapacitacionProvider) : ViewModel(){

    private var _capacitaciones = MutableStateFlow<List<CapacitacionInfo>>(emptyList())
    val capacitaciones: StateFlow<List<CapacitacionInfo>> = _capacitaciones

    init {
        _capacitaciones.value = capacitacionProvider.getCapacitaciones()
    }

    fun agregarCapacitacion(titulo: String, subtitulo: String) {
        val nuevaLista = _capacitaciones.value.toMutableList()
        nuevaLista.add(CapacitacionInfo(titulo, subtitulo, android.R.drawable.ic_menu_gallery))
        _capacitaciones.value = nuevaLista
    }
}