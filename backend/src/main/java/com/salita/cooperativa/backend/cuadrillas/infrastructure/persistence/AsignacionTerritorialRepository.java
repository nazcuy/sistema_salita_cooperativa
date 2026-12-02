package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsignacionTerritorialRepository
        extends JpaRepository<AsignacionTerritorial, Long> {

    List<AsignacionTerritorial> findByCuadrilla_IdOrderByFechaDesdeDesc(
            Long cuadrillaId
    );

    List<AsignacionTerritorial> findByCuadrilla_IdAndFechaHastaIsNullOrderByFechaDesdeDesc(
            Long cuadrillaId
    );

    Optional<AsignacionTerritorial>
    findByCuadrilla_IdAndBarrio_IdAndFechaHastaIsNull(
            Long cuadrillaId,
            Long barrioId
    );

    Optional<AsignacionTerritorial> findByIdAndCuadrilla_IdAndFechaHastaIsNull(
            Long id,
            Long cuadrillaId
    );

    boolean existsByCuadrilla_IdAndFechaHastaIsNull(Long cuadrillaId);
}