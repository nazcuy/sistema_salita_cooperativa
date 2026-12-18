package com.salita.cooperativa.backend.relevamientos.application.dto;

import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionDetalleResponse;
import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import com.salita.cooperativa.backend.relevamientos.domain.ConsentimientoRevisita;
import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import java.time.OffsetDateTime;

public record RelevamientoResponse(
    Long id,
    Long visitaId,
    Long casaId,
    Long hogarId,
    String hogarCodigo,
    Long integranteHogarId,
    Long personaId,
    String personaNombres,
    String personaApellidos,
    Long relevamientoHogarId,
    Integer cantidadHabitantesMayores,
    Integer cantidadHabitantesMenores,
    Long formularioId,
    String formularioCodigo,
    String formularioNombre,
    Long formularioVersionId,
    Integer numeroVersion,
    TipoFormulario tipoFormulario,
    Long relevamientoInicialId,
    OffsetDateTime fechaHoraInicio,
    OffsetDateTime fechaHoraFin,
    EstadoRelevamiento estado,
    Long registradoPorUsuarioId,
    String registradoPorNombreUsuario,
    Long revisadoPorUsuarioId,
    String revisadoPorNombreUsuario,
    OffsetDateTime fechaRevision,
    String observaciones,
    ConsentimientoRevisita consentimientoRevisita,
    OffsetDateTime fechaHoraConsentimientoRevisita,
    Long consentimientoRevisitaRegistradoPorUsuarioId,
    String consentimientoRevisitaRegistradoPorNombreUsuario,
    String observacionesConsentimientoRevisita,
    FormularioVersionDetalleResponse formulario) {}
