package com.salita.cooperativa.backend.personas.persona.application.dto;

import java.time.OffsetDateTime;

public record PersonaResponse(

        Long id,

        String nombres,
        String apellidos,
        Integer anioNacimiento,
        String observacionesIdentidad,

        boolean activo,

        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}