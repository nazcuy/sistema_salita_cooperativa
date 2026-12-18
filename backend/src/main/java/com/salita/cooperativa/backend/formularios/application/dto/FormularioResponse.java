package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import java.time.OffsetDateTime;

public record FormularioResponse(
    Long id,
    String codigo,
    String nombre,
    String descripcion,
    TipoFormulario tipo,
    boolean activo,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
