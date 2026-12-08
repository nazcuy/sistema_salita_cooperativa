package com.salita.cooperativa.backend.jornadas.application.dto;

import com.salita.cooperativa.backend.jornadas.domain.EstadoJornada;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialResponse;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record JornadaResponse(
    Long id,
    TipoJornada tipo,
    LocalDate fecha,
    EstadoJornada estado,
    Long asignacionTerritorialId,
    Long barrioId,
    String barrioCodigo,
    String barrioNombre,
    Long cuadrillaAsignadaId,
    String cuadrillaCodigo,
    String cuadrillaNombre,
    boolean alcanceCompleto,
    List<SectorTerritorialResponse> sectores,
    OffsetDateTime fechaHoraSalida,
    OffsetDateTime fechaHoraLlegada,
    String observaciones,
    Long creadaPorUsuarioId,
    String creadaPorNombreUsuario,
    List<JornadaHistorialCuadrillaResponse> historialCuadrillas) {}
