package com.catalogo.compose.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogo.compose.data.PeliculaRepository
import com.catalogo.compose.data.model.Pelicula
import com.catalogo.compose.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val repositorio: PeliculaRepository,
    private val peliculaId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Pelicula>>(UiState.Loading)
    val estado: StateFlow<UiState<Pelicula>> = _estado.asStateFlow()

    private val _eliminada = MutableStateFlow(false)
    val eliminada: StateFlow<Boolean> = _eliminada.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = UiState.Loading
            repositorio.obtener(peliculaId)
                .onSuccess { _estado.value = UiState.Success(it) }
                .onFailure { _estado.value = UiState.Error(it.message ?: "Error de conexión") }
        }
    }

    fun eliminar() {
        viewModelScope.launch {
            repositorio.eliminar(peliculaId)
                .onSuccess { _eliminada.value = true }
                .onFailure { _estado.value = UiState.Error(it.message ?: "No se pudo eliminar") }
        }
    }
}
