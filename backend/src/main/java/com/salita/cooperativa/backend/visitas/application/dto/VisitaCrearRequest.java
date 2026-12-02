package com.salita.cooperativa.backend.visitas.application.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record VisitaCrearRequest(
        @NotNull(message = "La casa es obligatoria")
        @Positive(message = "El ID de la casa debe ser positivo")
        Long casaId,

        @NotEmpty(message = "Debe indicar al menos un participante presente")
        @Size(max = 4, message = "Una visita admite como máximo cuatro participantes")
        List<
                @NotNull(message = "El ID de cada integrante de cuadrilla es obligatorio")
                @Positive(message = "El ID de cada integrante de cuadrilla debe ser positivo")
                Long
        > integrantesCuadrillaIds,

        @Positive(message = "El ID del responsable operativo debe ser positivo")
        Long responsableOperativoIntegranteCuadrillaId,

        @Size(max = 2000, message = "El motivo de delegación no puede superar los 2000 caracteres")
        String motivoDelegacion,

        @Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres")
        String observaciones
) {}
