package com.salita.cooperativa.backend.territorio.frente.application.dto;

import java.time.OffsetDateTime;

public record FrenteResponse(
        Long id,
        Long barrioId,
        String barrioCodigo,
        String barrioNombre,
        Long cuadriculaId,
        Integer cuadriculaNumero,
        Long manzanaId,
        Integer manzanaNumero,
        Long cuadraId,
        String cuadraLado,
        Integer numero,
        String referencia,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}