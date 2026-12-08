package com.salita.cooperativa.backend.jornadas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record JornadaCambiarCuadrillaRequest(
    @NotNull(message = "La nueva cuadrilla es obligatoria")
        @Positive(message = "El ID de la cuadrilla debe ser positivo")
        Long cuadrillaId,
    @NotBlank(message = "El motivo del cambio es obligatorio")
        @Size(min = 5, max = 2000, message = "El motivo debe tener entre 5 y 2000 caracteres")
        String motivo) {}
