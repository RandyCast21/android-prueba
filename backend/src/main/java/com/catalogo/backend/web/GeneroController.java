package com.catalogo.backend.web;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.catalogo.backend.dto.GeneroResponse;
import com.catalogo.backend.service.EstadisticaService;
import com.catalogo.backend.service.GeneroService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/generos")
@Tag(name = "Generos", description = "Generos del catalogo y estadisticas PL/SQL")
public class GeneroController {

    private final GeneroService generoService;
    private final EstadisticaService estadisticaService;

    public GeneroController(GeneroService generoService, EstadisticaService estadisticaService) {
        this.generoService = generoService;
        this.estadisticaService = estadisticaService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los generos")
    public List<GeneroResponse> listar() {
        return generoService.listar();
    }

    @GetMapping("/{id}/rating-promedio")
    @Operation(summary = "Rating promedio del genero (usa la funcion PL/SQL fn_rating_promedio_genero)")
    public Map<String, Object> ratingPromedio(@PathVariable Long id) {
        return Map.of("generoId", id, "ratingPromedio", estadisticaService.ratingPromedioGenero(id));
    }
}
