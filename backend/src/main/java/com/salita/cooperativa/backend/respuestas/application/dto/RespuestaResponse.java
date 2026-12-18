package com.salita.cooperativa.backend.respuestas.application.dto;

import com.salita.cooperativa.backend.formularios.domain.AlcancePregunta;
import com.salita.cooperativa.backend.formularios.domain.TipoRespuesta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RespuestaResponse(
    Long id,
    Long relevamientoId,
    Long relevamientoHogarId,
    Long preguntaId,
    String preguntaCodigo,
    String enunciado,
    TipoRespuesta tipoRespuesta,
    AlcancePregunta alcance,
    Long integranteHogarId,
    String valorTexto,
    BigDecimal valorNumero,
    LocalDate valorFecha,
    Boolean valorBooleano,
    Long opcionUnicaId,
    List<Long> opcionesIds,
    String observaciones) {}
