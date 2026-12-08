package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsignacionTerritorialRepository extends JpaRepository<AsignacionTerritorial, Long> {

  List<AsignacionTerritorial> findByCuadrilla_IdOrderByFechaDesdeDesc(Long cuadrillaId);

  List<AsignacionTerritorial> findByCuadrilla_IdAndFechaHastaIsNullOrderByFechaDesdeDesc(Long cuadrillaId);

  Optional<AsignacionTerritorial> findByCuadrilla_IdAndBarrio_IdAndFechaHastaIsNull(Long cuadrillaId, Long barrioId);

  Optional<AsignacionTerritorial> findByIdAndCuadrilla_IdAndFechaHastaIsNull(Long id, Long cuadrillaId);

  List<AsignacionTerritorial> findByBarrio_IdOrderByFechaDesdeDesc(Long barrioId);

  boolean existsByCuadrilla_IdAndFechaHastaIsNull(Long cuadrillaId);
}
