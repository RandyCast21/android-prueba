package com.catalogo.compose.data.model

/**
 * Modelos de dominio. Los nombres de campo coinciden con el JSON del backend,
 * por lo que Gson los deserializa directamente.
 */
data class Pelicula(
    val id: Long = 0,
    val titulo: String = "",
    val director: String? = null,
    val anio: Int? = null,
    val generoId: Long = 0,
    val genero: String? = null,
    val sinopsis: String? = null,
    val rating: Double? = null,
    val posterUrl: String? = null,
    val duracionMin: Int? = null
)

data class Genero(
    val id: Long,
    val nombre: String
)

data class EstadisticaGenero(
    val generoId: Long,
    val genero: String,
    val totalPeliculas: Long,
    val ratingPromedio: Double
)
