package com.salita.cooperativa.backend.jornadas.application.dto;

import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record JornadaCrearRequest(
    @NotNull(message = "El tipo de jornada es obligatorio") TipoJornada tipo,
    @NotNull(message = "La fecha de la jornada es obligatoria") LocalDate fecha,
    @NotNull(message = "La asignación territorial es obligatoria")
        @Positive(message = "El ID de la asignación territorial debe ser positivo")
        Long asignacionTerritorialId,
    List<@Valid SectorTerritorialRequest> sectores,
    @Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres") String observaciones) {}
