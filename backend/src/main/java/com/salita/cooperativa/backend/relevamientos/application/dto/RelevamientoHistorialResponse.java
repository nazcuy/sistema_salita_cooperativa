package com.salita.cooperativa.backend.relevamientos.application.dto;

import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;

import java.time.OffsetDateTime;

public record RelevamientoHistorialResponse(

        Long id,

        EstadoRelevamiento estadoAnterior,
        EstadoRelevamiento estadoNuevo,

        Long usuarioId,
        String nombreUsuario,

        OffsetDateTime fechaHora,

        String observaciones

) {
}