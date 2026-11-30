package com.salita.cooperativa.backend.territorio.hogar.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record HogarRequest(

        @NotNull(message = "La casa es obligatoria")
        @Positive(message = "El ID de la casa debe ser positivo")
        Long casaId,

        @NotBlank(message = "El codigo del hogar es obligatorio")
        @Size(max = 30, message = "El codigo no puede superar los 30 caracteres")
        String codigo,

        String observaciones

) {
}