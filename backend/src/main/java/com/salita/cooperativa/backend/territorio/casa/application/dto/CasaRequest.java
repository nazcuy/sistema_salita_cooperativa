package com.salita.cooperativa.backend.territorio.casa.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CasaRequest(

        @NotNull(message = "El frente es obligatorio")
        @Positive(message = "El ID del frente debe ser positivo")
        Long frenteId,

        @NotNull(message = "El numero interno es obligatorio")
        @Positive(message = "El numero interno debe ser positivo")
        Integer numeroEnFrente,

        String alturaDomiciliaria,

        String detalleDomicilio

) {
}