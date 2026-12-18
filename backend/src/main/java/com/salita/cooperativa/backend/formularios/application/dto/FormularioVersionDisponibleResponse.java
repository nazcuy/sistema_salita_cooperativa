package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import java.time.OffsetDateTime;

public record FormularioVersionDisponibleResponse(
    Long formularioVersionId,
    Long formularioId,
    String formularioCodigo,
    String formularioNombre,
    TipoFormulario tipo,
    Integer numeroVersion,
    String instrucciones,
    OffsetDateTime fechaPublicacion) {}
