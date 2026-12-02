package com.salita.cooperativa.backend.cuadrillas.application.dto;

import java.time.OffsetDateTime;

public record IntegranteResponse(

        Long id,
        Long usuarioId,
        String nombreUsuario,
        String email,

        String nombres,
        String apellidos,

        boolean activo,

        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}