package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.AlcancePregunta;
import com.salita.cooperativa.backend.formularios.domain.TipoRespuesta;

import java.time.OffsetDateTime;
import java.util.List;

public record PreguntaResponse(
        Long id,
        Long formularioVersionId,
        String codigo,
        String enunciado,
        String textoAyuda,
        TipoRespuesta tipoRespuesta,
        AlcancePregunta alcance,
        Integer orden,
        boolean obligatoria,
        List<PreguntaOpcionResponse> opciones,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}