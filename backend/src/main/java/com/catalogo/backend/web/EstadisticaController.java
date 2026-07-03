package com.catalogo.backend.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.catalogo.backend.dto.EstadisticaGeneroDto;
import com.catalogo.backend.service.EstadisticaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/estadisticas")
@Tag(name = "Estadisticas", description = "Reportes calculados en la base con PL/SQL")
public class EstadisticaController {

    private final EstadisticaService estadisticaService;

    public EstadisticaController(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    @GetMapping("/por-genero")
    @Operation(summary = "Total de peliculas y rating promedio por genero "
            + "(usa el procedimiento sp_estadisticas_por_genero con cursor de referencia)")
    public List<EstadisticaGeneroDto> porGenero() {
        return estadisticaService.estadisticasPorGenero();
    }
}
