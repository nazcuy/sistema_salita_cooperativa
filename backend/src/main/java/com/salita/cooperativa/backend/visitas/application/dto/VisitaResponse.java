package com.salita.cooperativa.backend.visitas.application.dto;

import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import java.time.OffsetDateTime;
import java.util.List;

public record VisitaResponse(
        Long id,
        Long cuadrillaId,
        String cuadrillaCodigo,
        String cuadrillaNombre,
        Long barrioId,
        String barrioCodigo,
        String barrioNombre,
        Long casaId,
        Integer numeroEnFrente,
        String alturaDomiciliaria,
        String detalleDomicilio,
        OffsetDateTime fechaHoraInicio,
        OffsetDateTime fechaHoraFin,
        ResultadoVisita resultado,
        EstadoVisita estado,
        String observaciones,
        Long registradaPorUsuarioId,
        String registradaPorNombreUsuario,
        Long responsableOperativoIntegranteCuadrillaId,
        Long responsableOperativoIntegranteId,
        String responsableOperativoNombre,
        String motivoDelegacion,
        List<VisitaParticipanteResponse> participantes
) {}
