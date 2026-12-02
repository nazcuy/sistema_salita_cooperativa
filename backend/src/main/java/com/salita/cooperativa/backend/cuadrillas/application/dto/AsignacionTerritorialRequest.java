package com.salita.cooperativa.backend.cuadrillas.application.dto;

import com.salita.cooperativa.backend.cuadrillas.domain.TipoAsignacionTerritorial;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AsignacionTerritorialRequest(

        @NotNull(message = "El barrio es obligatorio")
        @Positive(message = "El ID del barrio debe ser positivo")
        Long barrioId,

        @NotNull(message = "El tipo de asignación es obligatorio")
        TipoAsignacionTerritorial tipo,

        LocalDate fechaDesde,

        @Size(max = 2000)
        String observaciones

) {
}