package com.salita.cooperativa.backend.territorio.hogar.application.dto;

import java.time.OffsetDateTime;

public record HogarResponse(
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

        Long casaId,
        Integer casaNumeroEnFrente,
        String alturaDomiciliaria,

        String codigo,
        String observaciones,
        boolean activo,

        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}