package com.catalogo.backend.dto;

import com.catalogo.backend.domain.Genero;

public record GeneroResponse(Long id, String nombre) {

    public static GeneroResponse desde(Genero g) {
        return new GeneroResponse(g.getId(), g.getNombre());
    }
}
