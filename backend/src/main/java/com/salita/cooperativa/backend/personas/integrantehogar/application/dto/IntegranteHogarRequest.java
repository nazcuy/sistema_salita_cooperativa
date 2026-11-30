package com.salita.cooperativa.backend.personas.integrantehogar.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record IntegranteHogarRequest(

        @NotNull(message = "El hogar es obligatorio")
        @Positive(message = "El ID del hogar debe ser positivo")
        Long hogarId,

        @Size(max = 100, message = "El parentesco o vínculo no puede superar los 100 caracteres")
        String parentescoOVinculo,

        LocalDate fechaDesde,

        boolean confirmarVinculacionMultiple

) {
}