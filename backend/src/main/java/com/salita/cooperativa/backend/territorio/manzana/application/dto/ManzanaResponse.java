package com.salita.cooperativa.backend.territorio.manzana.application.dto;

import java.time.OffsetDateTime;

public record ManzanaResponse(
        Long id,
        Long barrioId,
        String barrioCodigo,
        String barrioNombre,
        Long cuadriculaId,
        Integer cuadriculaNumero,
        Integer numero,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}