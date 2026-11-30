package com.salita.cooperativa.backend.territorio.manzana.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ManzanaRequest(

        @NotNull(message = "La cuadrícula es obligatoria")
        Long cuadriculaId,

        @NotNull(message = "El numero es obligatorio")
        @Positive(message = "El numero debe ser positivo")
        Integer numero

) {
}