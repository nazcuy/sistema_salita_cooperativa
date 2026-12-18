package com.salita.cooperativa.backend.revisitas.application.dto;

import java.time.OffsetDateTime;

/** Una persona habilitada para una revisita, con el contexto territorial de su hogar. */
public record HogarHabilitadoRevisitaResponse(
    Long relevamientoInicialId,
    Long integranteHogarId,
    Long personaId,
    String personaNombres,
    String personaApellidos,
    Long visitaInicialId,
    Long formularioVersionInicialId,
    Long hogarId,
    String hogarCodigo,
    Long casaId,
    Integer numeroEnFrente,
    String alturaDomiciliaria,
    Long frenteId,
    Integer frenteNumero,
    Long cuadraId,
    String cuadraLado,
    Long manzanaId,
    Integer manzanaNumero,
    Long barrioId,
    String barrioNombre,
    OffsetDateTime fechaRevision,
    OffsetDateTime fechaHoraConsentimiento,
    Long visitaAbiertaId) {}
