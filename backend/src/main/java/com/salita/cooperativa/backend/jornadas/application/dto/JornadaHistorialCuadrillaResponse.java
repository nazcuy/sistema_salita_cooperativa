package com.salita.cooperativa.backend.jornadas.application.dto;

import java.time.OffsetDateTime;

public record JornadaHistorialCuadrillaResponse(
    Long id,
    Long cuadrillaAnteriorId,
    String cuadrillaAnteriorNombre,
    Long cuadrillaNuevaId,
    String cuadrillaNuevaNombre,
    Long usuarioId,
    String nombreUsuario,
    OffsetDateTime fechaHora,
    String motivo) {}
