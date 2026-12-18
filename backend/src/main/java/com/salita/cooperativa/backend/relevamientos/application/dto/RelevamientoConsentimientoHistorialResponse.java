package com.salita.cooperativa.backend.relevamientos.application.dto;

import com.salita.cooperativa.backend.relevamientos.domain.ConsentimientoRevisita;
import java.time.OffsetDateTime;

public record RelevamientoConsentimientoHistorialResponse(
    Long id,
    ConsentimientoRevisita consentimiento,
    Long usuarioId,
    String nombreUsuario,
    OffsetDateTime fechaHora,
    String observaciones) {}
