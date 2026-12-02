package com.salita.cooperativa.backend.relevamientos.application.dto;

import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionDetalleResponse;
import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;

import java.time.OffsetDateTime;

public record RelevamientoResponse(

        Long id,

        Long visitaId,
        Long casaId,

        Long hogarId,
        String hogarCodigo,

        Long formularioId,
        String formularioCodigo,
        String formularioNombre,
        Long formularioVersionId,
        Integer numeroVersion,

        OffsetDateTime fechaHoraInicio,
        OffsetDateTime fechaHoraFin,

        EstadoRelevamiento estado,

        Long registradoPorUsuarioId,
        String registradoPorNombreUsuario,

        Long revisadoPorUsuarioId,
        String revisadoPorNombreUsuario,
        OffsetDateTime fechaRevision,

        String observaciones,

        FormularioVersionDetalleResponse formulario

) {
}
