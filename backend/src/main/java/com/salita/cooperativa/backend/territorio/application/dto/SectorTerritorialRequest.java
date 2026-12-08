package com.salita.cooperativa.backend.territorio.application.dto;

import com.salita.cooperativa.backend.territorio.domain.TipoSectorTerritorial;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SectorTerritorialRequest(
    @NotNull(message = "El tipo de sector es obligatorio") TipoSectorTerritorial tipo,
    @NotNull(message = "El ID del sector es obligatorio") @Positive(message = "El ID del sector debe ser positivo")
        Long id) {}
