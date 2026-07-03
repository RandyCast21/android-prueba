package com.catalogo.compose.data

import com.catalogo.compose.data.model.Genero
import com.catalogo.compose.data.model.Pelicula
import com.catalogo.compose.data.remote.CatalogoApi
import com.catalogo.compose.data.remote.PeliculaRequestDto
import com.catalogo.compose.data.remote.RatingRequestDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Única fuente de datos para la UI. Encapsula la API y traslada las llamadas
 * al dispatcher de IO, devolviendo [Result] para un manejo de errores limpio.
 */
class PeliculaRepository(private val api: CatalogoApi) {

    suspend fun listar(buscar: String? = null): Result<List<Pelicula>> =
        io { api.listarPeliculas(buscar = buscar) }

    suspend fun obtener(id: Long): Result<Pelicula> =
        io { api.obtenerPelicula(id) }

    suspend fun crear(body: PeliculaRequestDto): Result<Pelicula> =
        io { api.crearPelicula(body) }

    suspend fun actualizar(id: Long, body: PeliculaRequestDto): Result<Pelicula> =
        io { api.actualizarPelicula(id, body) }

    suspend fun actualizarRating(id: Long, rating: Double): Result<Unit> =
        io { api.actualizarRating(id, RatingRequestDto(rating)) }

    suspend fun eliminar(id: Long): Result<Unit> =
        io { api.eliminarPelicula(id) }

    suspend fun generos(): Result<List<Genero>> =
        io { api.listarGeneros() }

    private suspend fun <T> io(bloque: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) { runCatching { bloque() } }
}
