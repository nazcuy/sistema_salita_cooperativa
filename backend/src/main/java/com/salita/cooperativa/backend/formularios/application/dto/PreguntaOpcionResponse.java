package com.salita.cooperativa.backend.formularios.application.dto;

import java.time.OffsetDateTime;

public record PreguntaOpcionResponse(
        Long id,
        Long preguntaId,
        String codigo,
        String etiqueta,
        Integer orden,
        OffsetDateTime createdAt
) {
}