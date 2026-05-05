package com.equinoterapia.app.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equinoterapia.app.data.CaballoService
import com.equinoterapia.app.domain.model.Caballo
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class InicioState {
    object Loading : InicioState()
    data class Success(val caballos: List<Caballo>) : InicioState()
    data class Error(val message: String) : InicioState()
}
@HiltViewModel
class InicioViewModel @Inject constructor(
    private val caballoService: CaballoService
) : ViewModel() {

    private val _uiState = MutableStateFlow<InicioState>(InicioState.Loading)
    val uiState: StateFlow<InicioState> = _uiState

    init {
        obtenerCaballos()
    }

    fun obtenerCaballos() {
        viewModelScope.launch {
            _uiState.value = InicioState.Loading
            try {
                val resultado = caballoService.obtenerCaballos()
                if (resultado.isNotEmpty()) {
                    _uiState.value = InicioState.Success(resultado)
                } else {
                    _uiState.value = InicioState.Error("No se encontraron caballos")
                }
            } catch (e: Exception) {
                _uiState.value = InicioState.Error(e.localizedMessage ?: "Error desconocido")
            }
        }
    }
}