package com.salita.cooperativa.backend.territorio.barrio.application.dto;

import java.time.OffsetDateTime;

public record BarrioResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}