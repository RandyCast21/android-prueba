package com.catalogo.compose.ui.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogo.compose.data.PeliculaRepository
import com.catalogo.compose.data.model.Genero
import com.catalogo.compose.data.remote.PeliculaRequestDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioUiState(
    val titulo: String = "",
    val director: String = "",
    val anio: String = "",
    val sinopsis: String = "",
    val rating: String = "",
    val posterUrl: String = "",
    val duracionMin: String = "",
    val generoId: Long? = null,
    val generos: List<Genero> = emptyList(),
    val esEdicion: Boolean = false,
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
) {
    val tituloValido: Boolean get() = titulo.isNotBlank()
    val generoValido: Boolean get() = generoId != null
    val formularioValido: Boolean get() = tituloValido && generoValido
}

class FormularioViewModel(
    private val repositorio: PeliculaRepository,
    private val peliculaId: Long?
) : ViewModel() {

    private val _estado = MutableStateFlow(FormularioUiState(esEdicion = peliculaId != null))
    val estado: StateFlow<FormularioUiState> = _estado.asStateFlow()

    init {
        cargarInicial()
    }

    private fun cargarInicial() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }

            val generos = repositorio.generos().getOrElse { emptyList() }

            if (peliculaId != null) {
                repositorio.obtener(peliculaId)
                    .onSuccess { p ->
                        _estado.update {
                            it.copy(
                                titulo = p.titulo,
                                director = p.director.orEmpty(),
                                anio = p.anio?.toString().orEmpty(),
                                sinopsis = p.sinopsis.orEmpty(),
                                rating = p.rating?.toString().orEmpty(),
                                posterUrl = p.posterUrl.orEmpty(),
                                duracionMin = p.duracionMin?.toString().orEmpty(),
                                generoId = p.generoId,
                                generos = generos,
                                cargando = false
                            )
                        }
                    }
                    .onFailure { e ->
                        _estado.update {
                            it.copy(cargando = false, error = e.message ?: "No se pudo cargar")
                        }
                    }
            } else {
                _estado.update { it.copy(generos = generos, cargando = false) }
            }
        }
    }

    fun onTitulo(v: String) = _estado.update { it.copy(titulo = v) }
    fun onDirector(v: String) = _estado.update { it.copy(director = v) }
    fun onAnio(v: String) = _estado.update { it.copy(anio = v.filter { c -> c.isDigit() }) }
    fun onSinopsis(v: String) = _estado.update { it.copy(sinopsis = v) }
    fun onRating(v: String) = _estado.update { it.copy(rating = v) }
    fun onPosterUrl(v: String) = _estado.update { it.copy(posterUrl = v) }
    fun onDuracion(v: String) = _estado.update { it.copy(duracionMin = v.filter { c -> c.isDigit() }) }
    fun onGenero(id: Long) = _estado.update { it.copy(generoId = id) }

    fun guardar() {
        val s = _estado.value
        if (!s.formularioValido) {
            _estado.update { it.copy(error = "Título y género son obligatorios") }
            return
        }

        val body = PeliculaRequestDto(
            titulo = s.titulo.trim(),
            director = s.director.trim().ifBlank { null },
            anio = s.anio.toIntOrNull(),
            generoId = s.generoId!!,
            sinopsis = s.sinopsis.trim().ifBlank { null },
            rating = s.rating.replace(',', '.').toDoubleOrNull(),
            posterUrl = s.posterUrl.trim().ifBlank { null },
            duracionMin = s.duracionMin.toIntOrNull()
        )

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null) }
            val resultado = if (peliculaId != null) {
                repositorio.actualizar(peliculaId, body)
            } else {
                repositorio.crear(body)
            }
            resultado
                .onSuccess { _estado.update { it.copy(guardando = false, guardado = true) } }
                .onFailure { e ->
                    _estado.update { it.copy(guardando = false, error = e.message ?: "No se pudo guardar") }
                }
        }
    }
}
