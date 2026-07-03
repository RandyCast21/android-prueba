package com.catalogo.backend.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.catalogo.backend.dto.ActualizarRatingRequest;
import com.catalogo.backend.dto.PeliculaRequest;
import com.catalogo.backend.dto.PeliculaResponse;
import com.catalogo.backend.service.EstadisticaService;
import com.catalogo.backend.service.PeliculaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/peliculas")
@Tag(name = "Peliculas", description = "CRUD del catalogo de peliculas")
public class PeliculaController {

    private final PeliculaService peliculaService;
    private final EstadisticaService estadisticaService;

    public PeliculaController(PeliculaService peliculaService, EstadisticaService estadisticaService) {
        this.peliculaService = peliculaService;
        this.estadisticaService = estadisticaService;
    }

    @GetMapping
    @Operation(summary = "Lista peliculas; permite filtrar por genero o buscar por titulo")
    public List<PeliculaResponse> listar(
            @RequestParam(required = false) Long generoId,
            @RequestParam(required = false) String buscar) {
        return peliculaService.listar(generoId, buscar);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene el detalle de una pelicula")
    public PeliculaResponse obtener(@PathVariable Long id) {
        return peliculaService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crea una nueva pelicula")
    public ResponseEntity<PeliculaResponse> crear(@Valid @RequestBody PeliculaRequest req) {
        PeliculaResponse creada = peliculaService.crear(req);
        return ResponseEntity.created(URI.create("/api/peliculas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una pelicula existente")
    public PeliculaResponse actualizar(@PathVariable Long id, @Valid @RequestBody PeliculaRequest req) {
        return peliculaService.actualizar(id, req);
    }

    @PatchMapping("/{id}/rating")
    @Operation(summary = "Actualiza solo el rating (usa el procedimiento PL/SQL sp_actualizar_rating)")
    public ResponseEntity<Void> actualizarRating(@PathVariable Long id,
            @Valid @RequestBody ActualizarRatingRequest req) {
        estadisticaService.actualizarRating(id, req.rating());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una pelicula")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        peliculaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
