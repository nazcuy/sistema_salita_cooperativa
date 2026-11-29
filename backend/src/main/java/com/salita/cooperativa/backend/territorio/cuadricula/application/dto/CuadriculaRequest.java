package com.salita.cooperativa.backend.territorio.cuadricula.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CuadriculaRequest(

        @NotNull(message = "El barrio es obligatorio")
        Long barrioId,

        @NotNull(message = "El numero es obligatorio")
        @Positive(message = "El numero debe ser positivo")
        Integer numero

) {
}