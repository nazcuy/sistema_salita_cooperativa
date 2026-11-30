package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;

import java.time.OffsetDateTime;
import java.util.List;

public record FormularioVersionDetalleResponse(
        Long id,
        Long formularioId,
        Integer numeroVersion,
        String instrucciones,
        EstadoVersionFormulario estado,
        OffsetDateTime fechaPublicacion,
        Long creadaPorUsuarioId,
        String creadaPorNombreUsuario,
        List<PreguntaResponse> preguntas,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
