package com.salita.cooperativa.backend.relevamientos.application.dto;

import java.time.LocalDate;

/** Persona vinculada y vigente en un hogar para una visita de relevamiento. */
public record IntegranteHogarRelevamientoResponse(
    Long integranteHogarId,
    Long personaId,
    String nombres,
    String apellidos,
    Integer anioNacimiento,
    String parentescoOVinculo,
    LocalDate fechaDesde) {}
