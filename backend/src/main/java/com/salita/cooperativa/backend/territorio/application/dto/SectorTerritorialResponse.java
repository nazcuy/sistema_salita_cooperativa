package com.salita.cooperativa.backend.territorio.application.dto;

import com.salita.cooperativa.backend.territorio.domain.TipoSectorTerritorial;

public record SectorTerritorialResponse(TipoSectorTerritorial tipo, Long id, String descripcion) {}
