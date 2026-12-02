package com.salita.cooperativa.backend.visitas.application.dto;

import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VisitaFinalizarRequest(
        @NotNull(message = "El resultado de la visita es obligatorio")
        ResultadoVisita resultado,

        @Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres")
        String observaciones
) {}
