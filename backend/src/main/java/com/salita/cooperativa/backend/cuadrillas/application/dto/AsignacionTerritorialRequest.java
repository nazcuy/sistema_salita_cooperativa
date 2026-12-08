package com.salita.cooperativa.backend.cuadrillas.application.dto;

import com.salita.cooperativa.backend.cuadrillas.domain.TipoAsignacionTerritorial;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record AsignacionTerritorialRequest(
    @NotNull(message = "El barrio es obligatorio") @Positive(message = "El ID del barrio debe ser positivo")
        Long barrioId,
    @NotNull(message = "El tipo de asignación es obligatorio") TipoAsignacionTerritorial tipo,
    LocalDate fechaDesde,
    @Size(max = 2000) String observaciones,
    List<@Valid SectorTerritorialRequest> sectores) {

  public AsignacionTerritorialRequest(
      Long barrioId, TipoAsignacionTerritorial tipo, LocalDate fechaDesde, String observaciones) {
    this(barrioId, tipo, fechaDesde, observaciones, List.of());
  }
}
