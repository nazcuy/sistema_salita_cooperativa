package com.salita.cooperativa.backend.territorio.cuadra.application.dto;

import java.time.OffsetDateTime;

public record CuadraResponse(
        Long id,
        Long barrioId,
        String barrioCodigo,
        String barrioNombre,
        Long cuadriculaId,
        Integer cuadriculaNumero,
        Long manzanaId,
        Integer manzanaNumero,
        String lado,
        String nombreOriginalCalle,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}