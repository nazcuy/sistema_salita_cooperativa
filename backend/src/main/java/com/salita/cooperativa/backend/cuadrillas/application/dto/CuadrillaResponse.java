package com.salita.cooperativa.backend.cuadrillas.application.dto;

import java.time.OffsetDateTime;

public record CuadrillaResponse(

        Long id,
        String codigo,
        String nombre,
        boolean activa,

        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}