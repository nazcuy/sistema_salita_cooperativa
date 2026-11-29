package com.salita.cooperativa.backend.territorio.cuadricula.application.dto;

import java.time.OffsetDateTime;

public record CuadriculaResponse(
        Long id,
        Long barrioId,
        String barrioCodigo,
        String barrioNombre,
        Integer numero,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}