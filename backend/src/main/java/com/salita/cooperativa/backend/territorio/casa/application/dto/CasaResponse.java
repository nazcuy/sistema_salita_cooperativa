package com.salita.cooperativa.backend.territorio.casa.application.dto;

import java.time.OffsetDateTime;

public record CasaResponse(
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
        Long frenteId,
        Integer frenteNumero,
        Integer numeroEnFrente,
        String alturaDomiciliaria,
        String detalleDomicilio,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}