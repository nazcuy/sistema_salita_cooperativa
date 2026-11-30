package com.salita.cooperativa.backend.formularios.application.dto;

import java.time.OffsetDateTime;

public record FormularioResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        boolean activo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}