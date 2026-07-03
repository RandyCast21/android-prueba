package com.catalogo.compose.ui.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogo.compose.data.PeliculaRepository
import com.catalogo.compose.data.model.Pelicula
import com.catalogo.compose.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ListaViewModel(private val repositorio: PeliculaRepository) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Pelicula>>>(UiState.Loading)
    val estado: StateFlow<UiState<List<Pelicula>>> = _estado.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = UiState.Loading
            val filtro = _busqueda.value.trim().ifBlank { null }
            repositorio.listar(buscar = filtro)
                .onSuccess { _estado.value = UiState.Success(it) }
                .onFailure { _estado.value = UiState.Error(it.message ?: "Error de conexión") }
        }
    }

    fun onBusquedaCambia(texto: String) {
        _busqueda.value = texto
    }
}
