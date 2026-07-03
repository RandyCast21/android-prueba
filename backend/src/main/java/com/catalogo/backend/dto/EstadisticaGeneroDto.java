package com.catalogo.backend.dto;

/**
 * Resultado de una fila del procedimiento sp_estadisticas_por_genero.
 */
public record EstadisticaGeneroDto(
        Long generoId,
        String genero,
        Long totalPeliculas,
        Double ratingPromedio
) {
}
