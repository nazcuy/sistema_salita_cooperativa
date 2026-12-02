package com.salita.cooperativa.backend.cuadrillas.application.dto;

import com.salita.cooperativa.backend.cuadrillas.domain.TipoAsignacionTerritorial;

import java.time.LocalDate;

public record AsignacionTerritorialResponse(

        Long id,

        Long cuadrillaId,
        String cuadrillaCodigo,
        String cuadrillaNombre,

        Long barrioId,
        String barrioCodigo,
        String barrioNombre,

        TipoAsignacionTerritorial tipo,

        LocalDate fechaDesde,
        LocalDate fechaHasta,

        String observaciones,

        boolean vigente

) {
}
