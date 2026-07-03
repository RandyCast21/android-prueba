package com.catalogo.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o actualizar una pelicula.
 * La validacion se aplica automaticamente con @Valid en el controller.
 */
public record PeliculaRequest(

        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 150, message = "El titulo no puede exceder 150 caracteres")
        String titulo,

        @Size(max = 120, message = "El director no puede exceder 120 caracteres")
        String director,

        @Min(value = 1888, message = "El anio minimo es 1888")
        @Max(value = 2100, message = "El anio maximo es 2100")
        Integer anio,

        @NotNull(message = "El genero es obligatorio")
        Long generoId,

        @Size(max = 1000, message = "La sinopsis no puede exceder 1000 caracteres")
        String sinopsis,

        @DecimalMin(value = "0.0", message = "El rating minimo es 0")
        @DecimalMax(value = "10.0", message = "El rating maximo es 10")
        Double rating,

        @Size(max = 500, message = "La URL del poster no puede exceder 500 caracteres")
        String posterUrl,

        @Positive(message = "La duracion debe ser positiva")
        Integer duracionMin

) {
}
