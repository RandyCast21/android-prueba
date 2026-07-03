package com.catalogo.compose.ui.common

/**
 * Estado genérico de una pantalla que carga datos de red.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val mensaje: String) : UiState<Nothing>
}
