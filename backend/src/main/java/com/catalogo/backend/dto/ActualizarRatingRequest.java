package com.catalogo.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record ActualizarRatingRequest(

        @NotNull(message = "El rating es obligatorio")
        @DecimalMin(value = "0.0", message = "El rating minimo es 0")
        @DecimalMax(value = "10.0", message = "El rating maximo es 10")
        Double rating

) {
}
