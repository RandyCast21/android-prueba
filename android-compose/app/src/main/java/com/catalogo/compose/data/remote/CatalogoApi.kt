package com.catalogo.compose.data.remote

import com.catalogo.compose.data.model.EstadisticaGenero
import com.catalogo.compose.data.model.Genero
import com.catalogo.compose.data.model.Pelicula
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato Retrofit contra la API REST del backend Spring Boot.
 * Ver docs/ENDPOINTS.md.
 */
interface CatalogoApi {

    @GET("api/peliculas")
    suspend fun listarPeliculas(
        @Query("generoId") generoId: Long? = null,
        @Query("buscar") buscar: String? = null
    ): List<Pelicula>

    @GET("api/peliculas/{id}")
    suspend fun obtenerPelicula(@Path("id") id: Long): Pelicula

    @POST("api/peliculas")
    suspend fun crearPelicula(@Body body: PeliculaRequestDto): Pelicula

    @PUT("api/peliculas/{id}")
    suspend fun actualizarPelicula(@Path("id") id: Long, @Body body: PeliculaRequestDto): Pelicula

    @PATCH("api/peliculas/{id}/rating")
    suspend fun actualizarRating(@Path("id") id: Long, @Body body: RatingRequestDto)

    @DELETE("api/peliculas/{id}")
    suspend fun eliminarPelicula(@Path("id") id: Long)

    @GET("api/generos")
    suspend fun listarGeneros(): List<Genero>

    @GET("api/estadisticas/por-genero")
    suspend fun estadisticasPorGenero(): List<EstadisticaGenero>
}
