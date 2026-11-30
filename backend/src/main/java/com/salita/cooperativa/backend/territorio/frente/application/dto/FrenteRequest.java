package com.salita.cooperativa.backend.territorio.frente.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FrenteRequest(

        @NotNull(message = "La cuadra es obligatoria")
        @Positive(message = "El ID de la cuadra debe ser positivo")
        Long cuadraId,

        @NotNull(message = "El numero es obligatorio")
        @Positive(message = "El numero debe ser positivo")
        Integer numero,

        String referencia

) {
}