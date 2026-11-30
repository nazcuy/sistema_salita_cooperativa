package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;

import java.time.OffsetDateTime;

public record FormularioVersionResponse(
        Long id,
        Long formularioId,
        Integer numeroVersion,
        String instrucciones,
        EstadoVersionFormulario estado,
        OffsetDateTime fechaPublicacion,
        Long creadaPorUsuarioId,
        String creadaPorNombreUsuario,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}