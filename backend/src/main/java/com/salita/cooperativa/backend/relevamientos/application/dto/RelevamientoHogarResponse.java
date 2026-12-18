package com.salita.cooperativa.backend.relevamientos.application.dto;

import java.time.OffsetDateTime;

public record RelevamientoHogarResponse(
    Long id,
    Long visitaId,
    Long casaId,
    Long hogarId,
    String hogarCodigo,
    Long formularioVersionId,
    Integer cantidadHabitantesMayores,
    Integer cantidadHabitantesMenores,
    Long registradoPorUsuarioId,
    String registradoPorNombreUsuario,
    String observaciones,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
