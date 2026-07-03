package com.catalogo.backend.dto;

import com.catalogo.backend.domain.Pelicula;

/**
 * Representacion de salida de una pelicula hacia los clientes.
 */
public record PeliculaResponse(
        Long id,
        String titulo,
        String director,
        Integer anio,
        Long generoId,
        String genero,
        String sinopsis,
        Double rating,
        String posterUrl,
        Integer duracionMin
) {

    public static PeliculaResponse desde(Pelicula p) {
        return new PeliculaResponse(
                p.getId(),
                p.getTitulo(),
                p.getDirector(),
                p.getAnio(),
                p.getGenero() != null ? p.getGenero().getId() : null,
                p.getGenero() != null ? p.getGenero().getNombre() : null,
                p.getSinopsis(),
                p.getRating() != null ? p.getRating().doubleValue() : null,
                p.getPosterUrl(),
                p.getDuracionMin()
        );
    }
}
