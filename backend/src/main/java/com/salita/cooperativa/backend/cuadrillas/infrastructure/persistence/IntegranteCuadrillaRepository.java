package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.IntegranteCuadrilla;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IntegranteCuadrillaRepository
        extends JpaRepository<IntegranteCuadrilla, Long> {

    List<IntegranteCuadrilla> findByCuadrilla_IdOrderByFechaDesdeDescPosicionAsc(
            Long cuadrillaId
    );

    List<IntegranteCuadrilla> findByCuadrilla_IdAndFechaHastaIsNullOrderByPosicionAsc(
            Long cuadrillaId
    );

    Optional<IntegranteCuadrilla> findByIntegrante_IdAndFechaHastaIsNull(
            Long integranteId
    );

    Optional<IntegranteCuadrilla> findByIntegrante_Usuario_IdAndFechaHastaIsNull(
            Long usuarioId
    );

    Optional<IntegranteCuadrilla> findByCuadrilla_IdAndPosicionAndFechaHastaIsNull(
            Long cuadrillaId,
            Short posicion
    );

    Optional<IntegranteCuadrilla> findByIdAndCuadrilla_IdAndFechaHastaIsNull(
            Long id,
            Long cuadrillaId
    );

    boolean existsByIntegrante_IdAndFechaHastaIsNull(Long integranteId);

    boolean existsByCuadrilla_IdAndFechaHastaIsNull(Long cuadrillaId);
}
