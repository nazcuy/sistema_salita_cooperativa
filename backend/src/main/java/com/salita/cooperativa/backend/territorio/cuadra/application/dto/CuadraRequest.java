package com.salita.cooperativa.backend.territorio.cuadra.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CuadraRequest(

        @NotNull(message = "La manzana es obligatoria")
        @Positive(message = "El ID de la manzana debe ser positivo")
        Long manzanaId,

        @NotBlank(message = "El lado es obligatorio")
        String lado,

        String nombreOriginalCalle

) {
}