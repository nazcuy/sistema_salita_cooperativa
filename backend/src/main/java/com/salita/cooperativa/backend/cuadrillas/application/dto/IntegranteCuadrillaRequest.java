package com.salita.cooperativa.backend.cuadrillas.application.dto;

import com.salita.cooperativa.backend.cuadrillas.domain.RolIntegranteCuadrilla;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record IntegranteCuadrillaRequest(

        @NotNull(message = "El integrante es obligatorio")
        @Positive(message = "El ID del integrante debe ser positivo")
        Long integranteId,

        @NotNull(message = "El rol es obligatorio")
        RolIntegranteCuadrilla rol,

        @NotNull(message = "La posición es obligatoria")
        @Min(value = 0, message = "La posición mínima es 0")
        @Max(value = 3, message = "La posición máxima es 3")
        Short posicion,

        LocalDate fechaDesde

) {
}