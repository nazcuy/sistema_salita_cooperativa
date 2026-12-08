package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorialSector;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsignacionTerritorialSectorRepository extends JpaRepository<AsignacionTerritorialSector, Long> {

  List<AsignacionTerritorialSector> findByAsignacionTerritorial_IdOrderByIdAsc(Long asignacionTerritorialId);
}
