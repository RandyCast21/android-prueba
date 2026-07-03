package com.catalogo.compose.data.remote

/** Cuerpo de creación/actualización de una película (coincide con PeliculaRequest del backend). */
data class PeliculaRequestDto(
    val titulo: String,
    val director: String?,
    val anio: Int?,
    val generoId: Long,
    val sinopsis: String?,
    val rating: Double?,
    val posterUrl: String?,
    val duracionMin: Int?
)

/** Cuerpo del PATCH de rating (invoca el procedimiento PL/SQL en el backend). */
data class RatingRequestDto(
    val rating: Double
)
